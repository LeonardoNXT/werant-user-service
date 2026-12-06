package dev.foundation.userservice.domain.message.events.user.payloads;

import java.util.UUID;

public record DeactivateUserEventPayload(UUID actorUserId, UUID affectedUserId, String reason) {
}
