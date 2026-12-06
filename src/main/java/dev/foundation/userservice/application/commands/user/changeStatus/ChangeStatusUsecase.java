package dev.foundation.userservice.application.commands.user.changeStatus;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.commands.retry.OptimisticLockingRetry;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.services.OutboxCreate.OutboxCreateService;
import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.message.events.user.ActivateUserEvent;
import dev.foundation.userservice.domain.message.events.user.payloads.ActivateUserEventPayload;
import dev.foundation.userservice.domain.message.events.user.payloads.BanUserEventPayload;
import dev.foundation.userservice.domain.message.events.user.payloads.DeactivateUserEventPayload;
import dev.foundation.userservice.domain.message.events.user.payloads.SuspendUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.ValueObjectException;
import jdk.jshell.Snippet;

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
                () -> {

                    Optional<User> user =
                        this.userCommandRepository.findById(UUID.fromString(input.affectedUserId()));

                    if (user.isEmpty()) {
                        throw new ApplicationException(
                            "User doesn't exist",
                            ChangeStatusUsecase.class.getSimpleName(),
                            "INVALID ARGUMENT",
                            400
                        );
                    }

                    User modifiedUser = this.changeStatus(
                        user.get(),
                        input.reason(),
                        actorUserId,
                        input.status(),
                        eventId,
                        createdAt
                    );

                    List<Outbox> outboxes =
                        OutboxCreateService.execute(modifiedUser.allDomainEvents(), createdAt);

                    return this.userCommandRepository.save(modifiedUser, outboxes);
                }, 0
            );

            return null;

        } catch (IllegalArgumentException e) {
            throw new ApplicationException(
                "Invalid user id",
                ChangeStatusUsecase.class.getSimpleName(),
                "INVALID ARGUMENT",
                400
            );
        }
    }

    private User changeStatus(
        User user,
        String reason,
        UUID actorUserId,
        StatusTypeEnum statusType,
        UUID eventId,
        Date date
    ) throws ValueObjectException {
        return switch (statusType) {
            case ACTIVATE -> {
                ActivateUserEventPayload payload =
                    new ActivateUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);

                yield user.activate(eventId, stringedPayload, date);
            }


            case SUSPEND -> {
                SuspendUserEventPayload payload =
                    new SuspendUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);

                yield user.suspend(eventId, stringedPayload, date);
            }
            case DEACTIVATE -> {
                DeactivateUserEventPayload payload =
                    new DeactivateUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);

                yield user.deactivate(eventId, stringedPayload, date);
            }

            case BAN -> {
                BanUserEventPayload payload =
                    new BanUserEventPayload(actorUserId, user.id(), reason);

                String stringedPayload = this.json.stringfy(payload);
                
                yield user.ban(eventId, stringedPayload, date);
            }
        };
    }
}
