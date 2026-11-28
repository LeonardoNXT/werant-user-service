package dev.foundation.userservice.application.commands.user.changeStatus;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.commands.retry.OptimisticLockingRetry;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.services.OutboxCreate.OutboxCreateService;
import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.ValueObjectException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ChangeStatusUsecase implements Usecase<ChangeStatusInput, Void> {
    private final UserCommandRepositoryPort userCommandRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;

    private ChangeStatusUsecase(
        UserCommandRepositoryPort userCommandRepository,
        IdGeneratorPort idGenerator,
        ClockPort clock
    ) {
        this.userCommandRepository = userCommandRepository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public static ChangeStatusUsecase Create(
        UserCommandRepositoryPort userCommandRepository,
        IdGeneratorPort idGenerator,
        ClockPort clock
    ) {
        return new ChangeStatusUsecase(userCommandRepository, idGenerator, clock);
    }

    public Void execute(ChangeStatusInput input) throws SystemException {
        try {
            UUID eventId = this.idGenerator.generate();
            Date createdAt = this.clock.nowIso8601();

            OptimisticLockingRetry.execute(
                () -> {

                    Optional<User> user =
                        this.userCommandRepository.findById(UUID.fromString(input.userId()));

                    if (user.isEmpty()) {
                        throw new ApplicationException(
                            "User doesn't exist",
                            ChangeStatusUsecase.class.getSimpleName(),
                            "INVALID ARGUMENT",
                            400
                        );
                    }

                    User modifiedUser = this.changeStatus(
                        input.status(),
                        user.get(),
                        input.reason(),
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
        StatusTypeEnum statusType,
        User user,
        String reason,
        UUID eventId,
        Date date
    ) throws ValueObjectException {
        return switch (statusType) {
            case StatusTypeEnum.ACTIVATE -> user.activate(reason, eventId, date);
            case StatusTypeEnum.SUSPEND -> user.suspend(reason, eventId, date);
            case StatusTypeEnum.DEACTIVATE -> user.deactivate(reason, eventId, date);
            case StatusTypeEnum.BAN -> user.ban(reason, eventId, date);
            default -> user;
        };
    }
}
