package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class ChangePasswordEvent extends DomainEvent {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.CHANGE_PASSWORD.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private ChangePasswordEvent(UUID eventId, UUID aggregateId, Date occurredAt) {
        super(eventId, aggregateId, null, eventType, aggregateType, null, occurredAt);
    }

    public static ChangePasswordEvent create(UUID eventId, UUID aggregateId, Date occurredAt) {
        return new ChangePasswordEvent(eventId, aggregateId, occurredAt);
    }
}
