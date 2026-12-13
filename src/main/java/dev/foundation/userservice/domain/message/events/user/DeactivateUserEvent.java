package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.events.user.payloads.DeactivateUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class DeactivateUserEvent extends DomainEvent<DeactivateUserEventPayload> {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.DEACTIVATE.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private DeactivateUserEvent(
        UUID eventId,
        UUID aggregateId,
        DeactivateUserEventPayload payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, occurredAt);
    }

    public static DeactivateUserEvent create(
        UUID eventId,
        UUID aggregateId,
        DeactivateUserEventPayload payload,
        Date occurredAt
    ) {
        return new DeactivateUserEvent(eventId, aggregateId, payload, occurredAt);
    }
}
