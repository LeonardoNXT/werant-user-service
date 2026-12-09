package dev.foundation.userservice.application.ports;

import dev.foundation.userservice.application.query.user.read_models.UserCredentialReadModel;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.domain.value_objects.Password;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.ValueObjectException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserQueryRepositoryPort {
    Optional<UserCredentialReadModel> findCredentialsByEmail(
        Email email
    ) throws InfrastructureException, ValueObjectException;
}
