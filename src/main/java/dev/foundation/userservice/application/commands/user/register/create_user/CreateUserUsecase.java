package dev.foundation.userservice.application.commands.user.register.create_user;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.commands.user.register.helpers.ValidatedInput;
import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.PasswordHasherPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.services.OutboxCreate.OutboxCreateService;
import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.ValueObjectException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CreateUserUsecase implements Usecase<CreateUserInputDto, CreateUserOutputDto> {
    private final UserCommandRepositoryPort userCommandRepositoryPort;
    private final IdGeneratorPort idGeneratorPort;
    private final PasswordHasherPort passwordHasherPort;
    private final ClockPort clockPort;

    private CreateUserUsecase(
        UserCommandRepositoryPort userCommandRepositoryPort,
        PasswordHasherPort passwordHasherPort,
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort
    ) {
        this.userCommandRepositoryPort = userCommandRepositoryPort;
        this.idGeneratorPort = idGeneratorPort;
        this.passwordHasherPort = passwordHasherPort;
        this.clockPort = clockPort;
    }

    public static CreateUserUsecase create(
        UserCommandRepositoryPort userCommandRepositoryPort,
        PasswordHasherPort passwordHasherPort,
        IdGeneratorPort idGeneratorPort,
        ClockPort clockPort
    ) {
        return new CreateUserUsecase(
            userCommandRepositoryPort,
            passwordHasherPort,
            idGeneratorPort,
            clockPort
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

        User user = this.createUser(validatedInput, input.numberVerified(), input.emailVerified());

        Date outboxDate = this.clockPort.nowIso8601();

        List<Outbox> outboxCreateOutput =
            OutboxCreateService.execute(user.allDomainEvents(), outboxDate);

        if (outboxCreateOutput.isEmpty()) {
            throw new ApplicationException(
                "No events found. Event generation is required to execute the registration " +
                    "usecase.",
                CreateUserUsecase.class.getSimpleName(),
                ViolationEnum.INTERNAL_ERROR,
                ExceptionType.INTERNAL_SERVER_ERROR
            );
        }

        userCommandRepositoryPort.persist(user, outboxCreateOutput);

        return new CreateUserOutputDto(
            user.id().toString(),
            user.email().value(),
            user.status().value()
        );
    }

    private ValidatedInput validateInput(
        String inputName,
        String inputUsername,
        String inputEmail,
        Optional<String> inputPhoneNumber,
        String inputPassword
    ) throws ValueObjectException {
        try {
            Name name = Name.create(inputName);
            Username username = Username.create(inputUsername);
            Email email = Email.create(inputEmail);
            Password password = Password.create(inputPassword);
            PhoneNumber phoneNumber =
                inputPhoneNumber.isPresent() ? PhoneNumber.create(inputPhoneNumber.get()) : null;
            return new ValidatedInput(name, username, email, phoneNumber, password);
        } catch (ValueObjectException e) {
            throw e.at(CreateUserUsecase.class.getSimpleName());
        }
    }

    private User createUser(
        ValidatedInput validInput,
        boolean numberVerified,
        boolean emailVerified
    ) throws SystemException {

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
            emailVerified,
            numberVerified,
            date,
            date,
            eventId
        );

    }


}
