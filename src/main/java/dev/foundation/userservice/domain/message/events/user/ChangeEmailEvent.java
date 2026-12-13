package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.events.user.payloads.ChangeEmailEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class ChangeEmailEvent extends DomainEvent<ChangeEmailEventPayload> {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.CHANGE_EMAIL.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private ChangeEmailEvent(
        UUID eventId,
        UUID aggregateId,
        ChangeEmailEventPayload payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, occurredAt);
    }

    public static ChangeEmailEvent create(
        UUID eventId,
        UUID aggregateId,
        ChangeEmailEventPayload payload,
        Date occurredAt
    ) {
        return new ChangeEmailEvent(eventId, aggregateId, payload, occurredAt);
    }
}
