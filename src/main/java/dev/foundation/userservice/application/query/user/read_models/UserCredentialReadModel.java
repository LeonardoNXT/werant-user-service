package dev.foundation.userservice.application.query.user.read_models;

import dev.foundation.userservice.domain.value_objects.AccountStatus;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.domain.value_objects.HashedPassword;
import dev.foundation.userservice.domain.value_objects.Name;

import java.util.UUID;

public record UserCredentialReadModel(UUID id, Email email, Name name,
                                      HashedPassword hashedPassword, AccountStatus status) {
}
