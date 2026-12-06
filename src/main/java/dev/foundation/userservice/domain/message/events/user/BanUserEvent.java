package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class BanUserEvent extends DomainEvent {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.BAN.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private BanUserEvent(
        UUID eventId,
        String reason,
        UUID aggregateId,
        String payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, reason, occurredAt);
    }

    public static BanUserEvent create(
        UUID eventId,
        String reason,
        UUID aggregateId,
        String payload,
        Date occurredAt
    ) {
        return new BanUserEvent(eventId, reason, aggregateId, payload, occurredAt);
    }
}
