package dev.foundation.userservice.application.query.user.validate_credentials;

import java.util.UUID;

public record ValidateCredentialsDto(UUID id, String email, String name) {
}
