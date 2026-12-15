package dev.foundation.userservice.infrastructure.db.projections.user;

import java.time.Instant;
import java.util.UUID;

public record UserCredentialProjection(
    UUID id,
    String email,
    String name,
    String password,
    String status,
    Instant statusChangedAt,
    Instant statusDeadlineAt
) {
}
