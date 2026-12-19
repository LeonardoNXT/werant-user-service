package dev.foundation.userservice.domain.events.entities.payloads;

import java.util.UUID;

public record CreateUserEventPayload(UUID userId, String username, String email) {
}
