package dev.foundation.userservice.application.commands.user.change_status;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.commands.retry.OptimisticLockingRetry;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.services.domain_events.DomainEventHandler;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.payloads.BanUserEventPayload;
import dev.foundation.userservice.domain.events.entities.payloads.DeactivateUserEventPayload;
import dev.foundation.userservice.domain.events.entities.payloads.ReactivateUserEventPayload;
import dev.foundation.userservice.domain.events.entities.payloads.SuspendUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class ChangeStatusUsecase implements Usecase<ChangeStatusInput, Void> {
    private final UserCommandRepositoryPort userCommandRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;
    private final DomainEventHandler<User> userDomainEventHandler;

    private ChangeStatusUsecase(
        UserCommandRepositoryPort userCommandRepository,
        IdGeneratorPort idGenerator,
        ClockPort clock,
        DomainEventHandler<User> userDomainEventHandler
    ) {
        this.userCommandRepository = Objects.requireNonNull(userCommandRepository, "userCommandRepository");
        this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.userDomainEventHandler = Objects.requireNonNull(userDomainEventHandler, "userDomainEventHandler");
    }

    public static ChangeStatusUsecase Create(
        UserCommandRepositoryPort userCommandRepository,
        IdGeneratorPort idGenerator,
        ClockPort clock,
        DomainEventHandler<User> userDomainEventHandler
    ) {
        return new ChangeStatusUsecase(
            userCommandRepository,
            idGenerator,
            clock,
            userDomainEventHandler
        );
    }

    public Void execute(ChangeStatusInput input) throws SystemException {
        try {
            UUID eventId = this.idGenerator.generate();
            Date createdAt = this.clock.nowIso8601();
            UUID actorUserId = UUID.fromString(input.actorUserId());
            UUID affectedUserId = UUID.fromString(input.affectedUserId());
            Date statusDeadlineAt = input.status() == StatusTypeEnum.ACTIVATE
                ? null
                : Date.create(input.statusDeadlineAt());

            PersistedStatusChange persisted = OptimisticLockingRetry.execute(
                ChangeStatusUsecase.class, () -> {

                    Optional<User> user = this.userCommandRepository.findById(affectedUserId);

                    if (user.isEmpty()) {
                        throw new ApplicationException(
                            "User doesn't exist",
                            ChangeStatusUsecase.class.getSimpleName(),
                            OriginResolver.currentMethod(),
                            ViolationEnum.INVALID_ARGUMENT
                        );
                    }

                    User modifiedUser = this.changeStatus(
                        user.get(),
                        input.reason(),
                        actorUserId,
                        input.status(),
                        eventId,
                        statusDeadlineAt,
                        createdAt
                    );

                    List<DomainEvent<?>> domainEvents = modifiedUser.allDomainEvents();
                    User savedUser = this.userCommandRepository.save(modifiedUser);

                    return new PersistedStatusChange(savedUser, domainEvents);
                }
            );

            this.userDomainEventHandler
                .handle(persisted.user())
                .accept(persisted.domainEvents());

            return null;

        } catch (IllegalArgumentException e) {
            throw new ApplicationException(
                "Invalid user id",
                ChangeStatusUsecase.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INVALID_ARGUMENT
            );
        }
    }

    private User changeStatus(
        User user,
        String reason,
        UUID actorUserId,
        StatusTypeEnum statusType,
        UUID eventId,
        Date statusDeadlineAt,
        Date date
    ) throws DomainException {
        return switch (statusType) {
            case ACTIVATE -> {
                ReactivateUserEventPayload payload = new ReactivateUserEventPayload(
                    actorUserId,
                    user.id(),
                    user.status().type().value(),
                    reason
                );

                yield user.activate(eventId, payload, date);
            }

            case SUSPEND -> {
                SuspendUserEventPayload payload =
                    new SuspendUserEventPayload(actorUserId, user.id(), reason);

                yield user.suspend(statusDeadlineAt, eventId, payload, date);
            }

            case DEACTIVATE -> {
                DeactivateUserEventPayload payload =
                    new DeactivateUserEventPayload(actorUserId, user.id(), reason);

                yield user.deactivate(statusDeadlineAt, eventId, payload, date);
            }

            case BAN -> {
                BanUserEventPayload payload =
                    new BanUserEventPayload(actorUserId, user.id(), reason);

                yield user.ban(statusDeadlineAt, eventId, payload, date);
            }
        };
    }

    private record PersistedStatusChange(User user, List<DomainEvent<?>> domainEvents) {
    }
}
