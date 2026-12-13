package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.events.user.payloads.ReactivateUserEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class ReactivateUserEvent extends DomainEvent<ReactivateUserEventPayload> {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.ACTIVATE.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private ReactivateUserEvent(
        UUID eventId,
        UUID aggregateId,
        ReactivateUserEventPayload payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, occurredAt);
    }

    public static ReactivateUserEvent create(
        UUID eventId,
        UUID aggregateId,
        ReactivateUserEventPayload payload,
        Date occurredAt
    ) {
        return new ReactivateUserEvent(eventId, aggregateId, payload, occurredAt);
    }
}
