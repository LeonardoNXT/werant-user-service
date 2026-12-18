package dev.foundation.userservice.domain.events.entities;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.payloads.CreateUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.Objects;
import java.util.UUID;

public class CreateUserEvent extends DomainEvent<CreateUserEventPayload> {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.CREATE.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private CreateUserEvent(
        UUID eventId,
        UUID aggregateId,
        CreateUserEventPayload payload,
        Date occurredAt
    ) {
        super(
            eventId,
            aggregateId,
            Objects.requireNonNull(payload, "payload"),
            eventType,
            aggregateType,
            occurredAt
        );
    }

    public static CreateUserEvent create(
        UUID eventId,
        UUID aggregateId,
        CreateUserEventPayload payload,
        Date occurredAt
    ) {
        return new CreateUserEvent(eventId, aggregateId, payload, occurredAt);
    }
}
