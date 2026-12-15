package dev.foundation.userservice.presentation.config.application;

import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusUsecase;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserUsecase;
import dev.foundation.userservice.application.ports.*;
import dev.foundation.userservice.application.services.domain_events.DomainEventHandler;
import dev.foundation.userservice.application.services.domain_events.UserDomainEventHandler;
import dev.foundation.userservice.domain.entities.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {

    @Bean
    public DomainEventHandler<User> userDomainEventHandler(
        UserNotificationPort userNotificationPort
    ) {
        return UserDomainEventHandler.create(userNotificationPort);
    }

    @Bean
    public CreateUserUsecase registerUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        IdGeneratorPort idGeneratorPort,
        PasswordHasherPort passwordHasherPort,
        ClockPort clockPort,
        DomainEventHandler<User> userDomainEventHandler
    ) {
        return CreateUserUsecase.create(
            userCommandRepositoryPort,
            passwordHasherPort,
            idGeneratorPort,
            clockPort,
            userDomainEventHandler
        );
    }

    @Bean
    public ChangeStatusUsecase changeStatusUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort,
        DomainEventHandler<User> userDomainEventHandler
    ) {
        return ChangeStatusUsecase.Create(
            userCommandRepositoryPort,
            idGeneratorPort,
            clockPort,
            userDomainEventHandler
        );
    }
}
