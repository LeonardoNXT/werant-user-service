package dev.foundation.userservice.infrastructure.db.mappers;

import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.models.Outbox;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OutboxMapperTest {

    @Test
    void shouldMapEventOutboxToOrmEntity() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-01T00:00:00Z");
        Date createdAt = Date.create("2026-12-01T00:00:01Z");
        String payload = "{\"source\": \"registration\"}";
        DomainEvent<String> event =
            new DomainEvent<>(eventId, aggregateId, payload, "create", "user", occurredAt);

        OutboxEntity entity = OutboxMapper.toOrm(Outbox.fromEvent(event, payload, createdAt));

        assertEquals(eventId, entity.getId());
        assertNull(entity.getCausationId());
        assertEquals(aggregateId, entity.getAggregateId());
        assertEquals("create", entity.getMessageType());
        assertEquals("event", entity.getMessageKind());
        assertEquals("user", entity.getAggregateType());
        assertEquals(payload, entity.getPayload());
        assertEquals(createdAt.value(), entity.getCreatedAt());
        assertEquals(createdAt.value(), entity.getUpdatedAt());
    }

    @Test
    void shouldMapCommandOutboxToOrmEntity() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID commandId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-01T00:00:00Z");
        Date createdAt = Date.create("2026-12-01T00:00:01Z");
        String payload = "{\"template\":\"user.welcome\"}";
        DomainEvent<String> sourceEvent =
            new DomainEvent<>(eventId, aggregateId, "{}", "create", "user", occurredAt);

        OutboxEntity entity = OutboxMapper.toOrm(
            Outbox.fromCommand(commandId, sourceEvent, "notification.send", payload, createdAt)
        );

        assertEquals(commandId, entity.getId());
        assertEquals(eventId, entity.getCausationId());
        assertEquals(aggregateId, entity.getAggregateId());
        assertEquals("notification.send", entity.getMessageType());
        assertEquals("command", entity.getMessageKind());
        assertEquals("user", entity.getAggregateType());
        assertEquals(payload, entity.getPayload());
    }
}
