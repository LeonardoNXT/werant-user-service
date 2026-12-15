package dev.foundation.userservice.infrastructure.db.models;

import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.CreateUserEvent;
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

    private Outbox createOutbox() throws DomainException {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create(OCCURRED_AT);
        Date createdAt = Date.create(CREATED_AT);

        DomainEvent<String> event =
            createDomainEvent(eventId, aggregateId, "user.created", "User", "{}", occurredAt);

        return Outbox.create(event, "{}", createdAt);
    }

    @Test
    void shouldCreateOutbox() throws DomainException {
        Outbox outbox = createOutbox();

        assertNotNull(outbox);
    }

    @Test
    void shouldNotInheritFromDomainEvent() throws DomainException {
        Outbox outbox = createOutbox();

        assertFalse(DomainEvent.class.isInstance(outbox));
    }

    @Test
    void shouldPreserveDomainEventId() throws DomainException {
        UUID eventId = UUID.randomUUID();

        DomainEvent<String> event = createDomainEvent(
            eventId,
            UUID.randomUUID(),
            "user.created",
            "User",
            "{}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{}", Date.create(CREATED_AT));

        assertEquals(eventId, outbox.eventId());
    }

    @Test
    void shouldPreserveAggregateId() throws DomainException {
        UUID aggregateId = UUID.randomUUID();

        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            aggregateId,
            "user.created",
            "User",
            "{}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{}", Date.create(CREATED_AT));

        assertEquals(aggregateId, outbox.aggregateId());
    }

    @Test
    void shouldPreserveEventType() throws DomainException {
        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "user.created",
            "User",
            "{}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{}", Date.create(CREATED_AT));

        assertEquals("user.created", outbox.eventType());
    }

    @Test
    void shouldPreserveAggregateType() throws DomainException {
        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "user.created",
            "User",
            "{}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{}", Date.create(CREATED_AT));

        assertEquals("User", outbox.aggregateType());
    }

    @Test
    void shouldPreservePayload() throws DomainException {
        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "user.created",
            "User",
            "{\"key\":\"value\"}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{\"key\":\"value\"}", Date.create(CREATED_AT));

        assertEquals("{\"key\":\"value\"}", outbox.payload());
    }

    @Test
    void shouldDefaultNullPayloadToEmptyJsonObject() throws DomainException {
        CreateUserEvent event = CreateUserEvent.create(
            UUID.randomUUID(),
            UUID.randomUUID(),
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, null, Date.create(CREATED_AT));

        assertEquals("{}", outbox.payload());
    }

    @Test
    void shouldPreserveOccurredAt() throws DomainException {
        Date occurredAt = Date.create(OCCURRED_AT);

        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "user.created",
            "User",
            "{}",
            occurredAt
        );

        Outbox outbox = Outbox.create(event, "{}", Date.create(CREATED_AT));

        assertEquals(occurredAt, outbox.occurredAt());
    }

    @Test
    void shouldSetCreatedAt() throws DomainException {
        Date createdAt = Date.create(CREATED_AT);

        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "user.created",
            "User",
            "{}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{}", createdAt);

        assertEquals(createdAt, outbox.createdAt());
    }

    @Test
    void shouldSetUpdatedAtToCreatedAt() throws DomainException {
        Date createdAt = Date.create(CREATED_AT);

        DomainEvent<String> event = createDomainEvent(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "user.created",
            "User",
            "{}",
            Date.create(OCCURRED_AT)
        );

        Outbox outbox = Outbox.create(event, "{}", createdAt);

        assertEquals(createdAt, outbox.updatedAt());
    }

    @Test
    void shouldStartWithDefaultRetryLimit() throws DomainException {
        Outbox outbox = createOutbox();

        assertEquals(5, outbox.retryLimit());
    }

    @Test
    void shouldStartWithZeroRetryCount() throws DomainException {
        Outbox outbox = createOutbox();

        assertEquals(0, outbox.retryCount());
    }

    @Test
    void shouldStartWithPendingStatus() throws DomainException {
        Outbox outbox = createOutbox();

        assertEquals("pending", outbox.status());
    }

    @Test
    void shouldStartWithoutProcessingStartedAt() throws DomainException {
        Outbox outbox = createOutbox();

        assertNull(outbox.processingStartedAt());
    }

    @Test
    void shouldStartWithoutLastAttemptAt() throws DomainException {
        Outbox outbox = createOutbox();

        assertNull(outbox.lastAttemptAt());
    }

    @Test
    void shouldStartWithoutNextAttemptAt() throws DomainException {
        Outbox outbox = createOutbox();

        assertNull(outbox.nextAttemptAt());
    }

    @Test
    void shouldStartWithoutPublishedAt() throws DomainException {
        Outbox outbox = createOutbox();

        assertNull(outbox.publishedAt());
    }

    @Test
    void shouldCreateOutboxFromCreateUserEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create(OCCURRED_AT);

        CreateUserEvent event = CreateUserEvent.create(eventId, aggregateId, occurredAt);

        Outbox outbox = Outbox.create(event, "{}", Date.create(CREATED_AT));

        assertEquals(event.eventId(), outbox.eventId());
        assertEquals(event.aggregateId(), outbox.aggregateId());
        assertEquals(event.eventType(), outbox.eventType());
        assertEquals(event.aggregateType(), outbox.aggregateType());
        assertEquals("{}", outbox.payload());
        assertEquals(event.occurredAt(), outbox.occurredAt());
    }
}
