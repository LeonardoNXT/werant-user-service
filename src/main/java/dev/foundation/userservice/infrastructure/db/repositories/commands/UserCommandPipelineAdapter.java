package dev.foundation.userservice.infrastructure.db.repositories.commands;

import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.mappers.OutboxMapper;
import dev.foundation.userservice.infrastructure.outbox.AggregateOutboxPipeline;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class UserCommandPipelineAdapter implements UserCommandRepositoryPort {

    private final UserCommandRepository userCommandRepository;
    private final AggregateOutboxPipeline<User> outboxPipeline;

    private UserCommandPipelineAdapter(
        UserCommandRepository userCommandRepository,
        AggregateOutboxPipeline<User> outboxPipeline
    ) {
        this.userCommandRepository = Objects.requireNonNull(
            userCommandRepository,
            "userCommandRepository"
        );
        this.outboxPipeline = Objects.requireNonNull(outboxPipeline, "outboxPipeline");
    }

    public static UserCommandPipelineAdapter create(
        UserCommandRepository userCommandRepository,
        AggregateOutboxPipeline<User> outboxPipeline
    ) {
        return new UserCommandPipelineAdapter(userCommandRepository, outboxPipeline);
    }

    @Override
    public Optional<User> findById(UUID id) throws InfrastructureException, DomainException {
        return this.userCommandRepository.findById(id);
    }

    @Override
    public void persist(User user) throws InfrastructureException {
        List<OutboxEntity> outboxEntities = buildOutboxEntities(user);
        this.userCommandRepository.persist(user, outboxEntities);
    }

    @Override
    public User save(User user) throws InfrastructureException, DomainException {
        List<OutboxEntity> outboxEntities = buildOutboxEntities(user);
        return this.userCommandRepository.save(user, outboxEntities);
    }

    @Override
    public void delete(
        UUID id,
        List<DomainEvent<?>> domainEvents
    ) throws InfrastructureException {
        List<OutboxEntity> outboxEntities = buildEventOutboxEntities(domainEvents);
        this.userCommandRepository.delete(id, outboxEntities);
    }

    private List<OutboxEntity> buildOutboxEntities(User user) throws InfrastructureException {
        try {
            return this.outboxPipeline
                .process(user)
                .stream()
                .map(OutboxMapper::toOrm)
                .toList();
        } catch (Exception e) {
            throw new InfrastructureException(
                e.getMessage(),
                UserCommandPipelineAdapter.class.getSimpleName(),
                OriginResolver.callerMethod(),
                ViolationEnum.PERSISTENCE_ERROR,
                e
            );
        }
    }

    private List<OutboxEntity> buildEventOutboxEntities(
        List<DomainEvent<?>> domainEvents
    ) throws InfrastructureException {
        try {
            return this.outboxPipeline
                .processEvents(domainEvents)
                .stream()
                .map(OutboxMapper::toOrm)
                .toList();
        } catch (Exception e) {
            throw new InfrastructureException(
                e.getMessage(),
                UserCommandPipelineAdapter.class.getSimpleName(),
                OriginResolver.callerMethod(),
                ViolationEnum.PERSISTENCE_ERROR,
                e
            );
        }
    }
}
