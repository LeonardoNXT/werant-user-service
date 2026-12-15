package dev.foundation.userservice.application.services.domain_events;

import dev.foundation.userservice.application.ports.UserNotificationPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.*;
import dev.foundation.userservice.domain.events.entities.payloads.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class UserDomainEventHandlerTest {

    private final UserNotificationPort notificationPort = mock(UserNotificationPort.class);
    private final UserDomainEventHandler handler = UserDomainEventHandler.create(notificationPort);

    private User createUser() throws DomainException {
        Date createdAt = Date.create("2026-12-01T00:00:00Z");
        return User.restore(
            UUID.randomUUID(),
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.active(),
            AccountContact.create(Email.create("leo@email.com"), PhoneNumber.create("21999999999")),
            UserVersion.create(0),
            HashedPassword.create("$2a$10$hashedpassword"),
            null,
            createdAt,
            createdAt
        );
    }

    @Test
    void shouldDispatchEachMappedEventToCorrespondingPortOperation() throws DomainException {
        User user = createUser();
        UUID actorId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-02T00:00:00Z");

        CreateUserEvent createEvent = CreateUserEvent.create(UUID.randomUUID(), user.id(), occurredAt);
        BanUserEvent banEvent = BanUserEvent.create(
            UUID.randomUUID(),
            user.id(),
            new BanUserEventPayload(actorId, user.id(), "ban reason"),
            occurredAt
        );
        SuspendUserEvent suspendEvent = SuspendUserEvent.create(
            UUID.randomUUID(),
            user.id(),
            new SuspendUserEventPayload(actorId, user.id(), "suspend reason"),
            occurredAt
        );
        DeactivateUserEvent deactivateEvent = DeactivateUserEvent.create(
            UUID.randomUUID(),
            user.id(),
            new DeactivateUserEventPayload(actorId, user.id(), "deactivate reason"),
            occurredAt
        );
        ReactivateUserEvent reactivateEvent = ReactivateUserEvent.create(
            UUID.randomUUID(),
            user.id(),
            new ReactivateUserEventPayload(actorId, user.id(), "suspended", "reactivate reason"),
            occurredAt
        );
        ChangeEmailEvent emailEvent = ChangeEmailEvent.create(
            UUID.randomUUID(),
            user.id(),
            new ChangeEmailEventPayload(actorId, user.id(), "email reason"),
            occurredAt
        );
        ChangePhoneNumberEvent phoneEvent = ChangePhoneNumberEvent.create(
            UUID.randomUUID(),
            user.id(),
            new ChangePhoneNumberEventPayload(actorId, user.id(), "phone reason"),
            occurredAt
        );
        ChangePasswordEvent passwordEvent = ChangePasswordEvent.create(
            UUID.randomUUID(),
            user.id(),
            occurredAt
        );

        List<DomainEvent<?>> events = List.of(
            createEvent,
            banEvent,
            suspendEvent,
            deactivateEvent,
            reactivateEvent,
            emailEvent,
            phoneEvent,
            passwordEvent
        );

        handler.handle(user).accept(events);

        verify(notificationPort).sendWelcomeNotification(user, createEvent);
        verify(notificationPort).sendBanNotification(user, banEvent);
        verify(notificationPort).sendSuspensionNotification(user, suspendEvent);
        verify(notificationPort).sendDeactivationNotification(user, deactivateEvent);
        verify(notificationPort).sendReactivationNotification(user, reactivateEvent);
        verify(notificationPort).sendEmailChangeNotification(user, emailEvent);
        verify(notificationPort).sendPhoneNumberChangeNotification(user, phoneEvent);
        verify(notificationPort).sendPasswordChangeNotification(user, passwordEvent);
        verifyNoMoreInteractions(notificationPort);
    }

    @Test
    void shouldIgnoreUnmappedEventsWithoutModifyingOriginalEvents() throws DomainException {
        User user = createUser();
        Date occurredAt = Date.create("2026-12-02T00:00:00Z");

        ChangeUsernameEvent usernameEvent = ChangeUsernameEvent.create(
            UUID.randomUUID(),
            user.id(),
            new ChangeUsernameEventPayload(UUID.randomUUID(), user.id(), "username update"),
            occurredAt
        );
        List<DomainEvent<?>> events = new ArrayList<>(List.of(usernameEvent));

        handler.handle(user).accept(events);

        verifyNoInteractions(notificationPort);
        assertEquals(List.of(usernameEvent), events);
    }

    @Test
    void shouldHandleEmptyAndNullEventListsSafely() throws DomainException {
        User user = createUser();

        handler.handle(user).accept(List.of());
        handler.handle(user).accept(null);

        verifyNoInteractions(notificationPort);
    }
}
