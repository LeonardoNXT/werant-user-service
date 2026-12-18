package dev.foundation.userservice.infrastructure.outbox;

import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.infrastructure.db.models.Outbox;

import java.util.Objects;
import java.util.UUID;

public final class OutboxBuildContext {
    private final IdGeneratorPort idGenerator;
    private final JsonPort json;
    private final Date createdAt;

    private OutboxBuildContext(IdGeneratorPort idGenerator, JsonPort json, Date createdAt) {
        this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator");
        this.json = Objects.requireNonNull(json, "json");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public static OutboxBuildContext create(
        IdGeneratorPort idGenerator,
        JsonPort json,
        Date createdAt
    ) {
        return new OutboxBuildContext(idGenerator, json, createdAt);
    }

    public UUID nextMessageId() {
        return this.idGenerator.generate();
    }

    public Date createdAt() {
        return this.createdAt;
    }

    public String serializePayload(Object payload) {
        if (payload == null) {
            return "{}";
        }
        if (payload instanceof String serialized) {
            return serialized;
        }
        return this.json.stringfy(payload);
    }

    public Outbox event(DomainEvent<?> event) {
        Objects.requireNonNull(event, "event");
        return Outbox.fromEvent(event, serializePayload(event.payload()), this.createdAt);
    }

    public Outbox command(DomainEvent<?> sourceEvent, String commandType, Object payload) {
        Objects.requireNonNull(sourceEvent, "sourceEvent");
        return Outbox.fromCommand(
            nextMessageId(),
            sourceEvent,
            commandType,
            serializePayload(payload),
            this.createdAt
        );
    }
}
