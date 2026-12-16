package dev.foundation.userservice.presentation.config.infrastructure.db.repositories;

import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.ports.UserQueryRepositoryPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.infrastructure.db.repositories.commands.UserCommandPipelineAdapter;
import dev.foundation.userservice.infrastructure.db.repositories.commands.UserCommandRepository;
import dev.foundation.userservice.infrastructure.db.repositories.queries.UserQueryRepository;
import dev.foundation.userservice.infrastructure.outbox.AggregateOutboxPipeline;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {

    @Bean
    public UserCommandRepository userCommandRepository(EntityManager entityManager) {
        return UserCommandRepository.create(entityManager);
    }

    @Bean
    public UserCommandRepositoryPort userCommandRepositoryPort(
        UserCommandRepository userCommandRepository,
        AggregateOutboxPipeline<User> userOutboxPipeline
    ) {
        return UserCommandPipelineAdapter.create(userCommandRepository, userOutboxPipeline);
    }

    @Bean
    public UserQueryRepositoryPort userQueryRepositoryPort(
        EntityManager entityManager
    ) {
        return UserQueryRepository.create(entityManager);
    }
}
