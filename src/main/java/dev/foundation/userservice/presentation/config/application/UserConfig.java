package dev.foundation.userservice.presentation.config.application;

import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusUsecase;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserUsecase;
import dev.foundation.userservice.application.ports.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {

    @Bean
    public CreateUserUsecase registerUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        IdGeneratorPort idGeneratorPort,
        PasswordHasherPort passwordHasherPort,
        ClockPort clockPort
    ) {
        return CreateUserUsecase.create(
            userCommandRepositoryPort,
            passwordHasherPort,
            idGeneratorPort,
            clockPort
        );
    }

    @Bean
    public ChangeStatusUsecase changeStatusUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        JsonPort jsonPort,
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort
    ) {
        return ChangeStatusUsecase.Create(
            userCommandRepositoryPort,
            jsonPort,
            idGeneratorPort,
            clockPort
        );
    }
}
