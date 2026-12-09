package dev.foundation.userservice.presentation.config.application;

import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusUsecase;
import dev.foundation.userservice.application.commands.user.register.RegisterUsecase;
import dev.foundation.userservice.application.ports.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {

    @Bean
    public RegisterUsecase registerUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        IdGeneratorPort idGeneratorPort,
        PasswordHasherPort passwordHasherPort,
        ClockPort clockPort
    ) {
        return RegisterUsecase.create(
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
