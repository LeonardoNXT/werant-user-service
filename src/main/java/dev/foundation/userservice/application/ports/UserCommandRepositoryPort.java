package dev.foundation.userservice.application.ports;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.InfrastructureException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserCommandRepositoryPort {
    Optional<User> findById(UUID id) throws InfrastructureException, DomainException;

    void persist(User user) throws InfrastructureException;

    User save(User user) throws InfrastructureException, DomainException;

    void delete(UUID id, List<DomainEvent<?>> domainEvents) throws InfrastructureException;
}
