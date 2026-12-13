package dev.foundation.userservice.domain.message;

import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class DomainEvent<T> extends Message<T> {

    public DomainEvent(
        UUID eventId,
        UUID aggregateId,
        T payload,
        String eventType,
        String aggregateType,
        Date occurredAt
    ) {
        super(eventId, aggregateId, eventType, aggregateType, payload, occurredAt);
    }
}