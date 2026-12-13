package dev.foundation.userservice.application.commands.user.change_status;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.commands.retry.OptimisticLockingRetry;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.services.OutboxCreate.OutboxCreateService;
import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.message.events.user.payloads.ReactivateUserEventPayload;
import dev.foundation.userservice.domain.message.events.user.payloads.BanUserEventPayload;
import dev.foundation.userservice.domain.message.events.user.payloads.DeactivateUserEventPayload;
import dev.foundation.userservice.domain.message.events.user.payloads.SuspendUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ChangeStatusUsecase implements Usecase<ChangeStatusInput, Void> {
    private final UserCommandRepositoryPort userCommandRepository;
    private final JsonPort json;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;

    private ChangeStatusUsecase(
        UserCommandRepositoryPort userCommandRepository,
        JsonPort json,
        IdGeneratorPort idGenerator,
        ClockPort clock
    ) {
        this.userCommandRepository = userCommandRepository;
        this.json = json;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public static ChangeStatusUsecase Create(
        UserCommandRepositoryPort userCommandRepository,
        JsonPort json,
        IdGeneratorPort idGenerator,
        ClockPort clock
    ) {
        return new ChangeStatusUsecase(userCommandRepository, json, idGenerator, clock);
    }

    public Void execute(ChangeStatusInput input) throws SystemException {
        try {
            UUID eventId = this.idGenerator.generate();
            Date createdAt = this.clock.nowIso8601();
            UUID actorUserId = UUID.fromString(input.actorUserId());

            OptimisticLockingRetry.execute(
                ChangeStatusUsecase.class, () -> {

                    Optional<User> user =
                        this.userCommandRepository.findById(UUID.fromString(input.affectedUserId()));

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
                        Date.create(input.statusDeadlineAt()),
                        createdAt
                    );

                    List<Outbox> outboxes =
                        OutboxCreateService.execute(modifiedUser.allDomainEvents(), createdAt);

                    return this.userCommandRepository.save(modifiedUser, outboxes);
                }
            );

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

                String stringedPayload = this.json.stringfy(payload);

                yield user.activate(eventId, stringedPayload, date);
            }


            case SUSPEND -> {
                SuspendUserEventPayload payload =
                    new SuspendUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);
                
                yield user.suspend(statusDeadlineAt, eventId, stringedPayload, date);
            }
            case DEACTIVATE -> {
                DeactivateUserEventPayload payload =
                    new DeactivateUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);

                yield user.deactivate(statusDeadlineAt, eventId, stringedPayload, date);
            }

            case BAN -> {
                BanUserEventPayload payload =
                    new BanUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);

                yield user.ban(statusDeadlineAt, eventId, stringedPayload, date);
            }
        };
    }
}
