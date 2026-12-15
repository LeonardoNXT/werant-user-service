package dev.foundation.userservice.domain.events.entities.payloads;

import java.util.UUID;

public record DeactivateUserEventPayload(UUID actorUserId, UUID affectedUserId, String reason) {
}
