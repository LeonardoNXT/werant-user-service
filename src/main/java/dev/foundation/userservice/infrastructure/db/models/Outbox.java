package dev.foundation.userservice.infrastructure.db.models;

import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.Objects;
import java.util.UUID;

public class Outbox {
    private final UUID eventId;
    private final UUID aggregateId;
    private final String eventType;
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

    private Outbox(DomainEvent<?> event, String payload, Date date) {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(date, "date");

        this.eventId = event.eventId();
        this.aggregateId = event.aggregateId();
        this.eventType = event.eventType();
        this.aggregateType = event.aggregateType();
        this.payload = payload != null ? payload : "{}";
        this.occurredAt = event.occurredAt();
        this.createdAt = date;
        this.updatedAt = date;
    }

    public static Outbox create(DomainEvent<?> event, String payload, Date date) {
        return new Outbox(event, payload, date);
    }

    public UUID eventId() {
        return this.eventId;
    }

    public UUID aggregateId() {
        return this.aggregateId;
    }

    public String eventType() {
        return this.eventType;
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
