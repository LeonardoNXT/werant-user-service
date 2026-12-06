package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class SuspendUserEvent extends DomainEvent {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.SUSPEND.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private SuspendUserEvent(
        UUID eventId,
        String reason,
        UUID aggregateId,
        String payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, reason, occurredAt);
    }

    public static SuspendUserEvent create(
        UUID eventId,
        String reason,
        UUID aggregateId,
        String payload,
        Date occurredAt
    ) {
        return new SuspendUserEvent(eventId, reason, aggregateId, payload, occurredAt);
    }
}
