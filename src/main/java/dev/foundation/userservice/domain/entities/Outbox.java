package dev.foundation.userservice.domain.entities;

import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.Message;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.Optional;
import java.util.UUID;

public class Outbox extends Message {
    private final int retryLimit = 5;
    private final int retryCount = 0;
    private final String status = "pending";
    private final Date processingStartedAt = null;
    private final Date lastAttemptAt = null;
    private final Date nextAttemptAt = null;
    private final Date publishedAt = null;
    private final Date createdAt;
    private final Date updatedAt;

    private Outbox(Message message, Date date) {
        super(
            message.eventId(),
            message.aggregateId(),
            message.eventType(),
            message.aggregateType(),
            message.payload(),
            message.reason(),
            message.occurredAt()
        );
        this.createdAt = date;
        this.updatedAt = date;
    }

    public static Outbox create(Message message, Date date) {
        return new Outbox(message, date);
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
