package dev.foundation.userservice.domain.events.entities.payloads;

import java.util.UUID;

public record ReactivateUserEventPayload(UUID actorUserId, UUID affectedUserId,
                                         String previousStatus, String reason) {
}
