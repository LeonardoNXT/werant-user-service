package dev.foundation.userservice.domain.message.events.user;

import dev.foundation.userservice.domain.enums.AggregateTypeEnum;
import dev.foundation.userservice.domain.enums.EventsEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.events.user.payloads.ChangePhoneNumberEventPayload;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.UUID;

public class ChangePhoneNumberEvent extends DomainEvent<ChangePhoneNumberEventPayload> {
    private final static String eventType =
        EventsEnum.USER_EVENTS_ENUM.CHANGE_PHONE_NUMBER.toString().toLowerCase();
    private final static String aggregateType = AggregateTypeEnum.USER.toString().toLowerCase();

    private ChangePhoneNumberEvent(
        UUID eventId,
        UUID aggregateId,
        ChangePhoneNumberEventPayload payload,
        Date occurredAt
    ) {
        super(eventId, aggregateId, payload, eventType, aggregateType, occurredAt);
    }

    public static ChangePhoneNumberEvent create(
        UUID eventId,
        UUID aggregateId,
        ChangePhoneNumberEventPayload payload,
        Date occurredAt
    ) {
        return new ChangePhoneNumberEvent(eventId, aggregateId, payload, occurredAt);
    }
}
