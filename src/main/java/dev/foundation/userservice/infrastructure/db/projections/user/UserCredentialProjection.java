package dev.foundation.userservice.infrastructure.db.projections.user;

import dev.foundation.userservice.domain.value_objects.UserStatus;

import java.util.UUID;

public record UserCredentialProjection(UUID id, String email, String name, String password,
                                       String status) {
}
