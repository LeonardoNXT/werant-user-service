package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.events.user.payloads.ChangeUsernameEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class ChangeUsernameEvent extends DomainEvent<ChangeUsernameEventPayload> {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.CHANGE_USERNAME.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private ChangeUsernameEvent(
        UUID eventId,
        UUID aggregateId,
        ChangeUsernameEventPayload payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, occurredAt);
    }

    public static ChangeUsernameEvent create(
        UUID eventId,
        UUID aggregateId,
        ChangeUsernameEventPayload payload,
        Date occurredAt
    ) {
        return new ChangeUsernameEvent(eventId, aggregateId, payload, occurredAt);
    }
}
