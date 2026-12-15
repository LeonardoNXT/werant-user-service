package dev.foundation.userservice.application.usecase;

import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusInput;
import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusUsecase;
import dev.foundation.userservice.application.commands.user.change_status.StatusTypeEnum;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.ports.UserNotificationPort;
import dev.foundation.userservice.application.services.domain_events.UserDomainEventHandler;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.enums.StatusEnum;
import dev.foundation.userservice.domain.events.entities.BanUserEvent;
import dev.foundation.userservice.domain.events.entities.ReactivateUserEvent;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChangeStatusUsecaseTest {

    private static final String NOW = "2026-12-01T00:00:00Z";
    private static final String DEADLINE = "2027-01-15T00:00:00Z";

    private final UserCommandRepositoryPort repository = mock(UserCommandRepositoryPort.class);
    private final IdGeneratorPort idGenerator = mock(IdGeneratorPort.class);
    private final ClockPort clock = mock(ClockPort.class);
    private final UserNotificationPort notificationPort = mock(UserNotificationPort.class);

    private ChangeStatusUsecase createUsecase() {
        return ChangeStatusUsecase.Create(
            repository,
            idGenerator,
            clock,
            UserDomainEventHandler.create(notificationPort)
        );
    }

    private User activeUser(UUID id) throws Exception {
        Date createdAt = Date.create("2026-11-01T00:00:00Z");
        return User.restore(
            id,
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.active(),
            AccountContact.create(Email.create("leo@email.com"), null),
            UserVersion.create(0),
            HashedPassword.create("$2a$10$hashedpassword"),
            null,
            createdAt,
            createdAt
        );
    }

    @Test
    void shouldDispatchBanNotificationOnlyAfterSaveCommits() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Date now = Date.create(NOW);

        User existing = activeUser(userId);
        when(idGenerator.generate()).thenReturn(eventId);
        when(clock.nowIso8601()).thenReturn(now);
        when(repository.findById(userId)).thenReturn(Optional.of(existing));
        when(repository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        ChangeStatusInput input = new ChangeStatusInput(
            StatusTypeEnum.BAN,
            actorId.toString(),
            DEADLINE,
            userId.toString(),
            "policy violation"
        );

        createUsecase().execute(input);

        InOrder inOrder = inOrder(repository, notificationPort);
        inOrder.verify(repository).save(any(User.class));
        inOrder.verify(notificationPort).sendBanNotification(any(User.class), any(BanUserEvent.class));
    }

    @Test
    void shouldNotDispatchNotificationDuringOptimisticLockRetryFailures() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Date now = Date.create(NOW);

        User existing = activeUser(userId);
        when(idGenerator.generate()).thenReturn(eventId);
        when(clock.nowIso8601()).thenReturn(now);
        when(repository.findById(userId)).thenReturn(Optional.of(existing));
        when(repository.save(any(User.class)))
            .thenThrow(new InfrastructureException(
                "conflict",
                "UserCommandRepository",
                "UserCommandRepository.save:120",
                ViolationEnum.OPTIMISTIC_LOCK_CONFLICT,
                new RuntimeException("lock")
            ))
            .thenAnswer(inv -> inv.getArgument(0));

        ChangeStatusInput input = new ChangeStatusInput(
            StatusTypeEnum.BAN,
            actorId.toString(),
            DEADLINE,
            userId.toString(),
            "policy violation"
        );

        createUsecase().execute(input);

        verify(repository, times(2)).save(any(User.class));
        verify(notificationPort, times(1))
            .sendBanNotification(any(User.class), any(BanUserEvent.class));
    }

    @Test
    void shouldNotDispatchNotificationWhenPersistenceFails() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Date now = Date.create(NOW);

        User existing = activeUser(userId);
        when(idGenerator.generate()).thenReturn(eventId);
        when(clock.nowIso8601()).thenReturn(now);
        when(repository.findById(userId)).thenReturn(Optional.of(existing));
        when(repository.save(any(User.class))).thenThrow(new InfrastructureException(
            "db down",
            "UserCommandRepository",
            "UserCommandRepository.save:140",
            ViolationEnum.PERSISTENCE_ERROR,
            new RuntimeException("db error")
        ));

        ChangeStatusInput input = new ChangeStatusInput(
            StatusTypeEnum.BAN,
            actorId.toString(),
            DEADLINE,
            userId.toString(),
            "policy violation"
        );

        assertThrows(InfrastructureException.class, () -> createUsecase().execute(input));

        verifyNoInteractions(notificationPort);
    }

    @Test
    void shouldDispatchReactivationNotificationWhenActivatingWithoutDeadline() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Date now = Date.create(NOW);
        Date createdAt = Date.create("2026-11-01T00:00:00Z");

        User suspended = User.restore(
            userId,
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.restore(StatusEnum.SUSPENDED, createdAt, Date.create(DEADLINE)),
            AccountContact.create(Email.create("leo@email.com"), null),
            UserVersion.create(1),
            HashedPassword.create("$2a$10$hashedpassword"),
            null,
            createdAt,
            createdAt
        );

        when(idGenerator.generate()).thenReturn(eventId);
        when(clock.nowIso8601()).thenReturn(now);
        when(repository.findById(userId)).thenReturn(Optional.of(suspended));
        when(repository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        ChangeStatusInput input = new ChangeStatusInput(
            StatusTypeEnum.ACTIVATE,
            actorId.toString(),
            null,
            userId.toString(),
            "appeal approved"
        );

        createUsecase().execute(input);

        verify(notificationPort)
            .sendReactivationNotification(any(User.class), any(ReactivateUserEvent.class));
    }
}
