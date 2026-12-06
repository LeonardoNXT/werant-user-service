package dev.foundation.userservice.domain.message.events.user.payloads;

import java.util.UUID;

public record SuspendUserEventPayload(UUID actorUserId, UUID affectedUserId, String reason) {
}
