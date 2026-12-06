package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class CreateUserEvent extends DomainEvent {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.CREATE.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private CreateUserEvent(UUID eventId, UUID aggregateId, Date occurredAt) {
        super(eventId, aggregateId, null, eventType, aggregateType, null, occurredAt);
    }

    public static CreateUserEvent create(UUID eventId, UUID aggregateId, Date occurredAt) {
        return new CreateUserEvent(eventId, aggregateId, occurredAt);
    }
}
