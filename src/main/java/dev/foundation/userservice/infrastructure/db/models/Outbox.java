package dev.foundation.userservice.infrastructure.db.models;

import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.Objects;
import java.util.UUID;

public class Outbox {
    private final UUID messageId;
    private final UUID causationId;
    private final UUID aggregateId;
    private final String messageType;
    private final OutboxMessageKindEnum messageKind;
    private final String aggregateType;
    private final String payload;
    private final Date occurredAt;
    private final int retryLimit = 5;
    private final int retryCount = 0;
    private final String status = "pending";
    private final Date processingStartedAt = null;
    private final Date lastAttemptAt = null;
    private final Date nextAttemptAt = null;
    private final Date publishedAt = null;
    private final Date createdAt;
    private final Date updatedAt;

    private Outbox(
        UUID messageId,
        UUID causationId,
        UUID aggregateId,
        String messageType,
        OutboxMessageKindEnum messageKind,
        String aggregateType,
        String payload,
        Date occurredAt,
        Date createdAt
    ) {
        this.messageId = Objects.requireNonNull(messageId, "messageId");
        this.causationId = causationId;
        this.aggregateId = Objects.requireNonNull(aggregateId, "aggregateId");
        this.messageType = requireNonBlank(messageType, "messageType");
        this.messageKind = Objects.requireNonNull(messageKind, "messageKind");
        this.aggregateType = requireNonBlank(aggregateType, "aggregateType");
        this.payload = payload != null ? payload : "{}";
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = createdAt;
    }

    public static Outbox fromEvent(DomainEvent<?> event, String payload, Date createdAt) {
        Objects.requireNonNull(event, "event");

        return new Outbox(
            event.eventId(),
            null,
            event.aggregateId(),
            event.eventType(),
            OutboxMessageKindEnum.EVENT,
            event.aggregateType(),
            payload,
            event.occurredAt(),
            createdAt
        );
    }

    public static Outbox fromCommand(
        UUID messageId,
        UUID causationId,
        UUID aggregateId,
        String aggregateType,
        String commandType,
        String payload,
        Date occurredAt,
        Date createdAt
    ) {
        return new Outbox(
            messageId,
            causationId,
            aggregateId,
            commandType,
            OutboxMessageKindEnum.COMMAND,
            aggregateType,
            payload,
            occurredAt,
            createdAt
        );
    }

    public static Outbox fromCommand(
        UUID messageId,
        DomainEvent<?> sourceEvent,
        String commandType,
        String payload,
        Date createdAt
    ) {
        Objects.requireNonNull(sourceEvent, "sourceEvent");

        return fromCommand(
            messageId,
            sourceEvent.eventId(),
            sourceEvent.aggregateId(),
            sourceEvent.aggregateType(),
            commandType,
            payload,
            sourceEvent.occurredAt(),
            createdAt
        );
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public UUID messageId() {
        return this.messageId;
    }

    public UUID causationId() {
        return this.causationId;
    }

    public UUID aggregateId() {
        return this.aggregateId;
    }

    public String messageType() {
        return this.messageType;
    }

    public OutboxMessageKindEnum messageKind() {
        return this.messageKind;
    }

    public String aggregateType() {
        return this.aggregateType;
    }

    public String payload() {
        return this.payload;
    }

    public Date occurredAt() {
        return this.occurredAt;
    }

    public int retryLimit() {
        return this.retryLimit;
    }

    public int retryCount() {
        return this.retryCount;
    }

    public String status() {
        return this.status;
    }

    public Date processingStartedAt() {
        return this.processingStartedAt;
    }

    public Date lastAttemptAt() {
        return this.lastAttemptAt;
    }

    public Date nextAttemptAt() {
        return this.nextAttemptAt;
    }

    public Date publishedAt() {
        return this.publishedAt;
    }

    public Date createdAt() {
        return this.createdAt;
    }

    public Date updatedAt() {
        return this.updatedAt;
    }
}
