package dev.foundation.userservice.domain.events;

import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class DomainEvent<T> {
    private final UUID eventId;
    private final UUID aggregateId;
    private final String eventType;
    private final String aggregateType;
    private final T payload;
    private final Date occurredAt;

    public DomainEvent(
        UUID eventId,
        UUID aggregateId,
        T payload,
        String eventType,
        String aggregateType,
        Date occurredAt
    ) {
        this.eventId = eventId;
        this.aggregateId = aggregateId;
        this.payload = payload;
        this.eventType = eventType;
        this.aggregateType = aggregateType;
        this.occurredAt = occurredAt;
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

    public T payload() {
        return this.payload;
    }

    public Date occurredAt() {
        return this.occurredAt;
    }
}
