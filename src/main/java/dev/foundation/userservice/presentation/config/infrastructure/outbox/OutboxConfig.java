package dev.foundation.userservice.presentation.config.infrastructure.outbox;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.infrastructure.notifications.UserNotificationCommandBuilders;
import dev.foundation.userservice.infrastructure.outbox.AggregateOutboxPipeline;
import dev.foundation.userservice.infrastructure.outbox.OutboxCommandRegistry;
import dev.foundation.userservice.infrastructure.outbox.user.UserCommandOutboxRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OutboxConfig {

    @Bean
    public OutboxCommandRegistry<User> userCommandOutboxRegistry(
        UserNotificationCommandBuilders notificationBuilders
    ) {
        return UserCommandOutboxRegistry.create(notificationBuilders);
    }

    @Bean
    public AggregateOutboxPipeline<User> userOutboxPipeline(
        OutboxCommandRegistry<User> userCommandOutboxRegistry,
        IdGeneratorPort idGeneratorPort,
        JsonPort jsonPort,
        ClockPort clockPort
    ) {
        return AggregateOutboxPipeline.create(
            userCommandOutboxRegistry,
            idGeneratorPort,
            jsonPort,
            clockPort
        );
    }
}
