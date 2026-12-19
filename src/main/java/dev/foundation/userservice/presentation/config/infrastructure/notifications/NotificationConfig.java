package dev.foundation.userservice.presentation.config.infrastructure.notifications;

import dev.foundation.userservice.infrastructure.notifications.UserNotificationCommandBuilders;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationConfig {

    @Bean
    public UserNotificationCommandBuilders userNotificationCommandBuilders() {
        return new UserNotificationCommandBuilders();
    }
}
