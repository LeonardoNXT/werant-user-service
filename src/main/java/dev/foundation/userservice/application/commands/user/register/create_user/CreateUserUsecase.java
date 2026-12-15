package dev.foundation.userservice.application.commands.user.register.create_user;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.commands.user.register.helpers.ValidatedInput;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.PasswordHasherPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.services.domain_events.DomainEventHandler;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class CreateUserUsecase implements Usecase<CreateUserInputDto, CreateUserOutputDto> {
    private final UserCommandRepositoryPort userCommandRepositoryPort;
    private final IdGeneratorPort idGeneratorPort;
    private final PasswordHasherPort passwordHasherPort;
    private final ClockPort clockPort;
    private final DomainEventHandler<User> userDomainEventHandler;

    private CreateUserUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        PasswordHasherPort passwordHasherPort,
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort,
        DomainEventHandler<User> userDomainEventHandler
    ) {
        this.userCommandRepositoryPort = Objects.requireNonNull(userCommandRepositoryPort, "userCommandRepositoryPort");
        this.idGeneratorPort = Objects.requireNonNull(idGeneratorPort, "idGeneratorPort");
        this.passwordHasherPort = Objects.requireNonNull(passwordHasherPort, "passwordHasherPort");
        this.clockPort = Objects.requireNonNull(clockPort, "clockPort");
        this.userDomainEventHandler = Objects.requireNonNull(userDomainEventHandler, "userDomainEventHandler");
    }

    public static CreateUserUsecase create(
        UserCommandRepositoryPort userCommandRepositoryPort,
        PasswordHasherPort passwordHasherPort,
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort,
        DomainEventHandler<User> userDomainEventHandler
    ) {
        return new CreateUserUsecase(
            userCommandRepositoryPort,
            passwordHasherPort,
            idGeneratorPort,
            clockPort,
            userDomainEventHandler
        );
    }

    public CreateUserOutputDto execute(CreateUserInputDto input) throws SystemException {

        ValidatedInput validatedInput = this.validateInput(
            input.name(),
            input.username(),
            input.email(),
            input.phoneNumber(),
            input.password()
        );

        User user = this.createUser(validatedInput);

        if (user.allDomainEvents().isEmpty()) {
            throw new ApplicationException(
                "No events found. Event generation is required to execute the registration " +
                    "usecase.",
                CreateUserUsecase.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INTERNAL_ERROR
            );
        }

        userCommandRepositoryPort.persist(user);

        this.userDomainEventHandler
            .handle(user)
            .accept(user.allDomainEvents());

        return new CreateUserOutputDto(
            user.id().toString(),
            user.contact().email().value(),
            user.status().type().value()
        );
    }

    private ValidatedInput validateInput(
        String inputName,
        String inputUsername,
        String inputEmail,
        Optional<String> inputPhoneNumber,
        String inputPassword
    ) throws DomainException {
        try {
            Name name = Name.create(inputName);
            Username username = Username.create(inputUsername);
            Email email = Email.create(inputEmail);
            Password password = Password.create(inputPassword);
            PhoneNumber phoneNumber =
                inputPhoneNumber.isPresent() ? PhoneNumber.create(inputPhoneNumber.get()) : null;
            return new ValidatedInput(name, username, email, phoneNumber, password);
        } catch (DomainException e) {
            throw e.at(CreateUserUsecase.class.getSimpleName());
        }
    }

    private User createUser(ValidatedInput validInput) throws SystemException {

        UUID userId = this.idGeneratorPort.generate();
        UUID eventId = this.idGeneratorPort.generate();
        Date date = this.clockPort.nowIso8601();

        HashedPassword hashedPassword = this.passwordHasherPort.hash(validInput.password());

        return User.create(
            userId,
            validInput.name(),
            validInput.username(),
            validInput.email(),
            validInput.phoneNumber(),
            hashedPassword,
            null,
            date,
            date,
            eventId
        );

    }
}
