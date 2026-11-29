package dev.foundation.userservice.presentation.config.application;

import dev.foundation.userservice.application.commands.user.changeStatus.ChangeStatusUsecase;
import dev.foundation.userservice.application.commands.user.register.RegisterUsecase;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.PasswordHasherPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserRegisterConfig {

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
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort
    ) {
        return ChangeStatusUsecase.Create(userCommandRepositoryPort, idGeneratorPort, clockPort);
    }
}
