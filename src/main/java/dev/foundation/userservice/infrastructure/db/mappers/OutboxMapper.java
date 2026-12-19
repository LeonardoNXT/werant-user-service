package dev.foundation.userservice.infrastructure.db.mappers;

import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.models.Outbox;

public class OutboxMapper {

    public static OutboxEntity toOrm(Outbox outbox) {
        return OutboxEntity
            .builder()
            .id(outbox.messageId())
            .causationId(outbox.causationId())
            .aggregateId(outbox.aggregateId())
            .messageType(outbox.messageType())
            .messageKind(outbox.messageKind().value())
            .aggregateType(outbox.aggregateType())
            .payload(outbox.payload())
            .occurredAt(outbox.occurredAt().value())
            .retryLimit(outbox.retryLimit())
            .retryCount(outbox.retryCount())
            .status(outbox.status())
            .processingStartedAt(
                outbox.processingStartedAt() != null ? outbox.processingStartedAt().value() : null)
            .lastAttemptAt(outbox.lastAttemptAt() != null ? outbox.lastAttemptAt().value() : null)
            .nextAttemptAt(outbox.nextAttemptAt() != null ? outbox.nextAttemptAt().value() : null)
            .publishedAt(outbox.publishedAt() != null ? outbox.publishedAt().value() : null)
            .createdAt(outbox.createdAt().value())
            .updatedAt(outbox.updatedAt().value())
            .build();
    }

    // Outbox never going to process in this service, and then, does not need any go back to domain.
}
