package dev.foundation.userservice.presentation.config.infrastructure.db.repositories;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.ports.UserQueryRepositoryPort;
import dev.foundation.userservice.infrastructure.db.repositories.commands.UserCommandRepository;
import dev.foundation.userservice.infrastructure.db.repositories.queries.UserQueryRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {

    @Bean
    public UserCommandRepositoryPort userCommandRepositoryPort(
        EntityManager entityManager,
        JsonPort jsonPort,
        ClockPort clockPort
    ) {
        return UserCommandRepository.create(entityManager, jsonPort, clockPort);
    }

    @Bean
    public UserQueryRepositoryPort userQueryRepositoryPort(
        EntityManager entityManager
    ) {
        return UserQueryRepository.create(entityManager);
    }
}
