package dev.foundation.userservice.domain.events.entities.payloads;

import java.util.UUID;

public record ChangeEmailEventPayload(UUID actorUserId, UUID affectedUserId, String reason) {
}
