package dev.foundation.userservice.infrastructure.db.models;

import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.CreateUserEvent;
import dev.foundation.userservice.domain.events.entities.payloads.CreateUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.DomainException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class OutboxTest {

    private static final String OCCURRED_AT = "2026-12-01T00:00:00Z";
    private static final String CREATED_AT = "2026-12-02T00:00:00Z";

    private DomainEvent<String> createDomainEvent(
        UUID eventId,
        UUID aggregateId,
        String eventType,
        String aggregateType,
        String payload,
        Date occurredAt
    ) {
        return new DomainEvent<>(eventId, aggregateId, payload, eventType, aggregateType, occurredAt);
    }

    private Outbox createEventOutbox() throws DomainException {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create(OCCURRED_AT);
        Date createdAt = Date.create(CREATED_AT);

        DomainEvent<String> event =
            createDomainEvent(eventId, aggregateId, "user.created", "user", "{}", occurredAt);

        return Outbox.fromEvent(event, "{}", createdAt);
    }

    @Test
    void shouldCreateOutboxFromEvent() throws DomainException {
        Outbox outbox = createEventOutbox();

        assertNotNull(outbox);
        assertEquals(OutboxMessageKindEnum.EVENT, outbox.messageKind());
        assertNull(outbox.causationId());
    }

    @Test
    void shouldNotInheritFromDomainEvent() throws DomainException {
        Outbox outbox = createEventOutbox();

        assertFalse(DomainEvent.class.isInstance(outbox));
    }

    @Test
    void shouldPreserveDomainEventFields() throws DomainException {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create(OCCURRED_AT);
        Date createdAt = Date.create(CREATED_AT);

        DomainEvent<String> event = createDomainEvent(
            eventId,
            aggregateId,
            "user.created",
            "user",
            "{\"key\":\"value\"}",
            occurredAt
        );

        Outbox outbox = Outbox.fromEvent(event, "{\"key\":\"value\"}", createdAt);

        assertEquals(eventId, outbox.messageId());
        assertNull(outbox.causationId());
        assertEquals(aggregateId, outbox.aggregateId());
        assertEquals("user.created", outbox.messageType());
        assertEquals(OutboxMessageKindEnum.EVENT, outbox.messageKind());
        assertEquals("user", outbox.aggregateType());
        assertEquals("{\"key\":\"value\"}", outbox.payload());
        assertEquals(occurredAt, outbox.occurredAt());
        assertEquals(createdAt, outbox.createdAt());
        assertEquals(createdAt, outbox.updatedAt());
    }

    @Test
    void shouldDefaultNullPayloadToEmptyJsonObject() throws DomainException {
        UUID aggregateId = UUID.randomUUID();
        CreateUserEvent event = CreateUserEvent.create(
            UUID.randomUUID(),
            aggregateId,
            new CreateUserEventPayload(aggregateId, "leonardox", "leo@email.com"),
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.fromEvent(event, null, Date.create(CREATED_AT));

        assertEquals("{}", outbox.payload());
    }

    @Test
    void shouldInitializeDefaultDeliveryMetadata() throws DomainException {
        Outbox outbox = createEventOutbox();

        assertEquals(5, outbox.retryLimit());
        assertEquals(0, outbox.retryCount());
        assertEquals("pending", outbox.status());
        assertNull(outbox.processingStartedAt());
        assertNull(outbox.lastAttemptAt());
        assertNull(outbox.nextAttemptAt());
        assertNull(outbox.publishedAt());
    }

    @Test
    void shouldCreateCommandOutboxLinkedToSourceEventViaCausationId() throws DomainException {
        UUID eventId = UUID.randomUUID();
        UUID commandId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create(OCCURRED_AT);
        Date createdAt = Date.create(CREATED_AT);

        CreateUserEvent sourceEvent = CreateUserEvent.create(
            eventId,
            aggregateId,
            new CreateUserEventPayload(aggregateId, "leonardox", "leo@email.com"),
            occurredAt
        );

        Outbox commandOutbox = Outbox.fromCommand(
            commandId,
            sourceEvent,
            "notification.send",
            "{\"template\":\"user.welcome\"}",
            createdAt
        );

        assertEquals(commandId, commandOutbox.messageId());
        assertEquals(eventId, commandOutbox.causationId());
        assertEquals(aggregateId, commandOutbox.aggregateId());
        assertEquals("notification.send", commandOutbox.messageType());
        assertEquals(OutboxMessageKindEnum.COMMAND, commandOutbox.messageKind());
        assertEquals("user", commandOutbox.aggregateType());
        assertEquals("{\"template\":\"user.welcome\"}", commandOutbox.payload());
        assertEquals(occurredAt, commandOutbox.occurredAt());
        assertEquals(createdAt, commandOutbox.createdAt());
    }

    @Test
    void shouldRejectBlankCommandType() throws DomainException {
        UUID aggregateId = UUID.randomUUID();
        CreateUserEvent sourceEvent = CreateUserEvent.create(
            UUID.randomUUID(),
            aggregateId,
            new CreateUserEventPayload(aggregateId, "leonardox", "leo@email.com"),
            Date.create(OCCURRED_AT)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> Outbox.fromCommand(
                UUID.randomUUID(),
                sourceEvent,
                "   ",
                "{}",
                Date.create(CREATED_AT)
            )
        );
    }
}
