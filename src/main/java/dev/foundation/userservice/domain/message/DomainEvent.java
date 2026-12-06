package dev.foundation.userservice.domain.message;

import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class DomainEvent extends Message {


    public DomainEvent(
        UUID eventId,
        UUID aggregateId,
        String payload,
        String eventType,
        String aggregateType,
        String reason,
        Date occurredAt
    ) {
        super(eventId, aggregateId, eventType, aggregateType, payload, reason, occurredAt);
    }

    public UUID eventId() {
        return this.eventId;
    }

    public UUID aggregateId() {
        return this.aggregateId;
    }

    public String eventType() {
        return this.eventType;
    }

    public String aggregateType() {
        return this.aggregateType;
    }

    public String reason() {
        return this.reason;
    }

    public Date occurredAt() {
        return this.occurredAt;
    }
}