package dev.foundation.userservice.infrastructure.outbox;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.BanUserEvent;
import dev.foundation.userservice.domain.events.entities.ChangeUsernameEvent;
import dev.foundation.userservice.domain.events.entities.payloads.BanUserEventPayload;
import dev.foundation.userservice.domain.events.entities.payloads.ChangeUsernameEventPayload;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.infrastructure.db.models.Outbox;
import dev.foundation.userservice.infrastructure.db.models.OutboxMessageKindEnum;
import dev.foundation.userservice.infrastructure.packages.Json;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AggregateOutboxPipelineTest {

    private final IdGeneratorPort idGenerator = mock(IdGeneratorPort.class);
    private final ClockPort clock = mock(ClockPort.class);
    private final JsonPort json = new Json();

    private User activeUser(UUID userId) throws Exception {
        Date createdAt = Date.create("2026-12-01T00:00:00Z");
        return User.restore(
            userId,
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
    void shouldAlwaysProduceDomainEventAndFlatMapMultipleCommandsForSameEvent() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID firstCommandId = UUID.randomUUID();
        UUID secondCommandId = UUID.randomUUID();
        UUID thirdCommandId = UUID.randomUUID();
        Date banDate = Date.create("2026-12-02T00:00:00Z");
        Date deadline = Date.create("2027-01-15T00:00:00Z");
        Date outboxDate = Date.create("2026-12-02T00:00:01Z");

        when(clock.nowIso8601()).thenReturn(outboxDate);
        when(idGenerator.generate()).thenReturn(firstCommandId, secondCommandId, thirdCommandId);

        OutboxCommandRegistry<User> populatedRegistry = new MultiCommandTestRegistry();

        AggregateOutboxPipeline<User> pipeline =
            AggregateOutboxPipeline.create(populatedRegistry, idGenerator, json, clock);

        User banned = activeUser(userId).ban(
            deadline,
            eventId,
            new BanUserEventPayload(actorId, userId, "abuse"),
            banDate
        );

        List<Outbox> messages = pipeline.process(banned);

        assertEquals(4, messages.size());

        Outbox domainEventMessage = messages.get(0);
        assertEquals(eventId, domainEventMessage.messageId());
        assertNull(domainEventMessage.causationId());
        assertEquals("ban", domainEventMessage.messageType());
        assertEquals(OutboxMessageKindEnum.EVENT, domainEventMessage.messageKind());

        assertEquals(firstCommandId, messages.get(1).messageId());
        assertEquals(eventId, messages.get(1).causationId());
        assertEquals("notification.send", messages.get(1).messageType());
        assertEquals(OutboxMessageKindEnum.COMMAND, messages.get(1).messageKind());

        assertEquals(secondCommandId, messages.get(2).messageId());
        assertEquals(eventId, messages.get(2).causationId());
        assertEquals("audit.log", messages.get(2).messageType());
        assertEquals(OutboxMessageKindEnum.COMMAND, messages.get(2).messageKind());

        assertEquals(thirdCommandId, messages.get(3).messageId());
        assertEquals(eventId, messages.get(3).causationId());
        assertEquals("webhook.dispatch", messages.get(3).messageType());
        assertEquals(OutboxMessageKindEnum.COMMAND, messages.get(3).messageKind());
    }

    @Test
    void shouldProduceOnlyDomainEventWhenNoCommandIsRegistered() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-02T00:00:00Z");
        Date outboxDate = Date.create("2026-12-02T00:00:01Z");

        when(clock.nowIso8601()).thenReturn(outboxDate);

        OutboxCommandRegistry<User> emptyRegistry = new AbstractOutboxCommandRegistry<>(Map.of()) {
        };
        AggregateOutboxPipeline<User> pipeline =
            AggregateOutboxPipeline.create(emptyRegistry, idGenerator, json, clock);

        User updated = activeUser(userId).changeUsername(
            Username.create("newleonardo"),
            eventId,
            new ChangeUsernameEventPayload(userId, userId, "rename"),
            occurredAt
        );

        List<Outbox> messages = pipeline.process(updated);

        assertEquals(1, messages.size());
        assertEquals(eventId, messages.getFirst().messageId());
        assertEquals(OutboxMessageKindEnum.EVENT, messages.getFirst().messageKind());
        verifyNoInteractions(idGenerator);
    }

    @Test
    void shouldReturnEmptyListWhenAggregateHasNoDomainEvents() throws Exception {
        OutboxCommandRegistry<User> emptyRegistry = new AbstractOutboxCommandRegistry<>(Map.of()) {
        };
        AggregateOutboxPipeline<User> pipeline =
            AggregateOutboxPipeline.create(emptyRegistry, idGenerator, json, clock);

        List<Outbox> messages = pipeline.process(activeUser(UUID.randomUUID()));

        assertTrue(messages.isEmpty());
        verifyNoInteractions(clock);
        verifyNoInteractions(idGenerator);
    }

    @Test
    void shouldConvertStandaloneDomainEventsToEventOutboxMessages() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-02T00:00:00Z");
        Date outboxDate = Date.create("2026-12-02T00:00:01Z");

        when(clock.nowIso8601()).thenReturn(outboxDate);

        OutboxCommandRegistry<User> emptyRegistry = new AbstractOutboxCommandRegistry<>(Map.of()) {
        };
        AggregateOutboxPipeline<User> pipeline =
            AggregateOutboxPipeline.create(emptyRegistry, idGenerator, json, clock);

        ChangeUsernameEvent event = ChangeUsernameEvent.create(
            eventId,
            userId,
            new ChangeUsernameEventPayload(userId, userId, "rename"),
            occurredAt
        );

        List<Outbox> messages = pipeline.processEvents(List.of(event));

        assertEquals(1, messages.size());
        assertEquals(eventId, messages.getFirst().messageId());
        assertEquals(OutboxMessageKindEnum.EVENT, messages.getFirst().messageKind());
        assertNull(messages.getFirst().causationId());
    }

    private static final class MultiCommandTestRegistry extends AbstractOutboxCommandRegistry<User> {
        private MultiCommandTestRegistry() {
            super(buildMap());
        }

        private static Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<User, DomainEvent<?>>>> buildMap() {
            Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<User, DomainEvent<?>>>> map =
                new HashMap<>();

            registerSingle(
                map,
                BanUserEvent.class,
                (u, e, ctx) -> ctx.command(e, "notification.send", Map.of("channel", "email"))
            );
            register(
                map,
                BanUserEvent.class,
                (u, e, ctx) -> List.of(
                    ctx.command(e, "audit.log", Map.of("action", "ban")),
                    ctx.command(e, "webhook.dispatch", Map.of("event", "ban"))
                )
            );
            return map;
        }
    }
}
