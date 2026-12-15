package dev.foundation.userservice.infrastructure.db.repositories.commands;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.entities.UserEntity;
import dev.foundation.userservice.infrastructure.db.mappers.OutboxMapper;
import dev.foundation.userservice.infrastructure.db.mappers.UserMapper;
import dev.foundation.userservice.infrastructure.db.models.Outbox;
import dev.foundation.userservice.infrastructure.db.repositories.Repository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class UserCommandRepository extends Repository implements UserCommandRepositoryPort {

    private final JsonPort json;
    private final ClockPort clock;

    protected UserCommandRepository(EntityManager entityManager, JsonPort json, ClockPort clock) {
        super(entityManager);
        this.json = Objects.requireNonNull(json, "json");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public static UserCommandRepository create(
        EntityManager entityManager,
        JsonPort json,
        ClockPort clock
    ) {
        return new UserCommandRepository(entityManager, json, clock);
    }

    @Override
    public Optional<User> findById(UUID id) throws InfrastructureException, DomainException {
        try {
            UserEntity userEntity = this.entityManager.find(UserEntity.class, id);

            if (userEntity == null) {
                return Optional.empty();
            }

            User user = UserMapper.toDomain(userEntity);

            return Optional.of(user);
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Override
    @Transactional(rollbackFor = SystemException.class)
    public void persist(User user) throws InfrastructureException {

        try {
            UserEntity userEntity = UserMapper.toOrm(user);
            List<OutboxEntity> outboxEntities = createOutboxEntities(user.allDomainEvents());

            entityManager.persist(userEntity);

            outboxEntities.forEach(entityManager::persist);

            entityManager.flush();

        } catch (ConstraintViolationException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (EntityExistsException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_ALREADY_EXISTS,
                UserCommandRepository.class,
                e
            );
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Override
    @Transactional(rollbackFor = SystemException.class)
    public User save(User user) throws InfrastructureException, DomainException {

        try {
            UserEntity userEntity = UserMapper.toOrm(user);
            List<OutboxEntity> outboxEntities = createOutboxEntities(user.allDomainEvents());

            UserEntity entitySaved = entityManager.merge(userEntity);

            outboxEntities.forEach(entityManager::persist);

            entityManager.flush();

            return UserMapper.toDomain(entitySaved);

        } catch (OptimisticLockException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.OPTIMISTIC_LOCK_CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (EntityExistsException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_ALREADY_EXISTS,
                UserCommandRepository.class,
                e
            );
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        } catch (DomainException e) {
            throw e;
        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Override
    @Transactional(rollbackFor = SystemException.class)
    public void delete(
        UUID id,
        List<DomainEvent<?>> domainEvents
    ) throws InfrastructureException {

        try {
            List<OutboxEntity> outboxEntities = createOutboxEntities(domainEvents);

            UserEntity reference = entityManager.getReference(UserEntity.class, id);

            entityManager.remove(reference);

            outboxEntities.forEach(entityManager::persist);

            entityManager.flush();

        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );

        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    private List<OutboxEntity> createOutboxEntities(
        List<DomainEvent<?>> domainEvents
    ) throws DomainException {
        if (domainEvents == null || domainEvents.isEmpty()) {
            return List.of();
        }

        Date outboxDate = this.clock.nowIso8601();

        return domainEvents
            .stream()
            .map(event -> Outbox.create(event, serializePayload(event.payload()), outboxDate))
            .map(OutboxMapper::toOrm)
            .toList();
    }

    private String serializePayload(Object payload) {
        if (payload == null) {
            return "{}";
        }
        if (payload instanceof String serialized) {
            return serialized;
        }
        return this.json.stringfy(payload);
    }
}
