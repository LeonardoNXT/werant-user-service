package dev.foundation.userservice.infrastructure.outbox.user;

import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.*;
import dev.foundation.userservice.domain.events.entities.payloads.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.infrastructure.db.models.Outbox;
import dev.foundation.userservice.infrastructure.db.models.OutboxMessageKindEnum;
import dev.foundation.userservice.infrastructure.notifications.NotificationCommandPayload;
import dev.foundation.userservice.infrastructure.notifications.UserNotificationCommandBuilders;
import dev.foundation.userservice.infrastructure.outbox.OutboxBuildContext;
import dev.foundation.userservice.infrastructure.packages.Json;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserCommandOutboxRegistryTest {

    private final IdGeneratorPort idGenerator = mock(IdGeneratorPort.class);
    private final JsonPort json = new Json();
    private final UserCommandOutboxRegistry registry =
        UserCommandOutboxRegistry.create(new UserNotificationCommandBuilders());

    private User createUser() throws Exception {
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
    void shouldBuildNotificationCommandForEveryMappedUserDomainEvent() throws Exception {
        User user = createUser();
        UUID actorId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-02T00:00:00Z");
        Date createdAt = Date.create("2026-12-02T00:00:01Z");

        when(idGenerator.generate()).thenAnswer(inv -> UUID.randomUUID());
        OutboxBuildContext context = OutboxBuildContext.create(idGenerator, json, createdAt);

        List<EventExpectation> expectations = List.of(
            new EventExpectation(
                CreateUserEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new CreateUserEventPayload(
                        user.id(),
                        user.username().value(),
                        user.contact().email().value()
                    ),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_WELCOME
            ),
            new EventExpectation(
                BanUserEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new BanUserEventPayload(actorId, user.id(), "ban reason"),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_BAN
            ),
            new EventExpectation(
                SuspendUserEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new SuspendUserEventPayload(actorId, user.id(), "suspend reason"),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_SUSPENSION
            ),
            new EventExpectation(
                DeactivateUserEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new DeactivateUserEventPayload(actorId, user.id(), "deactivate reason"),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_DEACTIVATION
            ),
            new EventExpectation(
                ReactivateUserEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new ReactivateUserEventPayload(actorId, user.id(), "suspended", "appeal approved"),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_REACTIVATION
            ),
            new EventExpectation(
                ChangeEmailEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new ChangeEmailEventPayload(actorId, user.id(), "email reason"),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_EMAIL_CHANGE
            ),
            new EventExpectation(
                ChangePhoneNumberEvent.create(
                    UUID.randomUUID(),
                    user.id(),
                    new ChangePhoneNumberEventPayload(actorId, user.id(), "phone reason"),
                    occurredAt
                ),
                UserNotificationCommandBuilders.TEMPLATE_PHONE_NUMBER_CHANGE
            ),
            new EventExpectation(
                ChangePasswordEvent.create(UUID.randomUUID(), user.id(), occurredAt),
                UserNotificationCommandBuilders.TEMPLATE_PASSWORD_CHANGE
            )
        );

        for (EventExpectation expectation : expectations) {
            List<Outbox> commands = registry.buildCommands(user, expectation.event(), context);

            assertEquals(1, commands.size(), "Expected 1 command for " + expectation.template());
            Outbox command = commands.getFirst();

            assertNotEquals(expectation.event().eventId(), command.messageId());
            assertEquals(expectation.event().eventId(), command.causationId());
            assertEquals(user.id(), command.aggregateId());
            assertEquals(UserNotificationCommandBuilders.SEND_NOTIFICATION_COMMAND, command.messageType());
            assertEquals(OutboxMessageKindEnum.COMMAND, command.messageKind());

            NotificationCommandPayload payload =
                json.toClass(command.payload(), NotificationCommandPayload.class);
            assertEquals(expectation.template(), payload.template());
            assertEquals(user.id(), payload.recipientUserId());
            assertEquals("leo@email.com", payload.recipientEmail());
            assertEquals("Leonardo Silva", payload.recipientName());
        }
    }

    @Test
    void shouldReturnEmptyListForUnmappedEvents() throws Exception {
        User user = createUser();
        Date occurredAt = Date.create("2026-12-02T00:00:00Z");
        OutboxBuildContext context =
            OutboxBuildContext.create(idGenerator, json, Date.create("2026-12-02T00:00:01Z"));

        ChangeUsernameEvent unmappedEvent = ChangeUsernameEvent.create(
            UUID.randomUUID(),
            user.id(),
            new ChangeUsernameEventPayload(user.id(), user.id(), "rename"),
            occurredAt
        );

        List<Outbox> commands = registry.buildCommands(user, unmappedEvent, context);

        assertTrue(commands.isEmpty());
    }

    private record EventExpectation(DomainEvent<?> event, String template) {
    }
}
