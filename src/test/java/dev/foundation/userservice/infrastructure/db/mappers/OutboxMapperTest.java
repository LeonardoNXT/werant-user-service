package dev.foundation.userservice.infrastructure.db.mappers;

import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.models.Outbox;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutboxMapperTest {
    @Test
    void shouldPreserveDomainEventPayload() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Date occurredAt = Date.create("2026-12-01T00:00:00Z");
        String payload = "{\"source\": \"registration\"}";
        DomainEvent<String> event =
            new DomainEvent<>(eventId, aggregateId, payload, "create", "user", occurredAt);

        OutboxEntity entity =
            OutboxMapper.toOrm(Outbox.create(event, payload, Date.create("2026-12-01T00:00:01Z")));

        assertEquals(payload, entity.getPayload());
    }
}
