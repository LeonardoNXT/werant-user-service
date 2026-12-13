package dev.foundation.userservice.domain.message.events.user.payloads;

import java.util.UUID;

public record ReactivateUserEventPayload(UUID actorUserId, UUID affectedUserId,
                                         String previousStatus, String reason) {
}
