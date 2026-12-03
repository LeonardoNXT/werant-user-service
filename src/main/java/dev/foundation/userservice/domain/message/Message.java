package dev.foundation.userservice.domain.message;

import dev.foundation.userservice.domain.value_objects.Date;

import java.util.Optional;
import java.util.UUID;

public class Message {
    protected final UUID eventId;
    protected final UUID aggregateId;
    protected final String eventType;
    protected final String aggregateType;
    protected final String payload;
    protected final String reason;
    protected final Date occurredAt;
v

    protected Message(
        UUID eventId,
        UUID aggregateId,
        String eventType,
        String aggregateType,
        String payload,
        String reason,
        Date occurredAt
    ) {
        this.eventId = eventId;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.aggregateType = aggregateType;
        this.payload = payload;
        this.reason = reason;
        this.occurredAt = occurredAt;
    }
}