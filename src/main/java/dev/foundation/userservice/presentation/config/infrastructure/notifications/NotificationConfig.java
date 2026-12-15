package dev.foundation.userservice.presentation.config.infrastructure.notifications;

import dev.foundation.userservice.application.ports.UserNotificationPort;
import dev.foundation.userservice.infrastructure.notifications.UserNotificationAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationConfig {

    @Bean
    public UserNotificationPort userNotificationPort() {
        return new UserNotificationAdapter();
    }
}
