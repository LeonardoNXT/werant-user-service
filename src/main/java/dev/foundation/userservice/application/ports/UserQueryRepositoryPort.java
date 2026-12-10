package dev.foundation.userservice.application.ports;

import dev.foundation.userservice.application.query.user.read_models.UserCredentialReadModel;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.errors.InfrastructureException;

import java.util.Optional;

public interface UserQueryRepositoryPort {
    Optional<UserCredentialReadModel> findCredentialsByEmail(
        Email email
    ) throws InfrastructureException;
}
