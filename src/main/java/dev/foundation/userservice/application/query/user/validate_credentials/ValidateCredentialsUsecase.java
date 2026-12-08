package dev.foundation.userservice.application.query.user.validate_credentials;

import dev.foundation.userservice.application.Usecase;
import dev.foundation.userservice.application.ports.PasswordHasherPort;
import dev.foundation.userservice.application.ports.UserQueryRepositoryPort;
import dev.foundation.userservice.application.query.user.read_models.UserCredentialReadModel;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.domain.value_objects.Password;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.SystemException;

import java.util.Optional;

public class ValidateCredentialsUsecase implements Usecase<ValidateCredentialsInputDto,
    ValidateCredentialsDto> {
    private final UserQueryRepositoryPort userQueryRepository;
    private final PasswordHasherPort passwordHasher;

    public ValidateCredentialsUsecase(
        UserQueryRepositoryPort userQueryRepository,
        PasswordHasherPort passwordHasher
    ) {
        this.userQueryRepository = userQueryRepository;
        this.passwordHasher = passwordHasher;
    }

    public static ValidateCredentialsUsecase create(
        UserQueryRepositoryPort userQueryRepository,
        PasswordHasherPort passwordHasher
    ) {
        return new ValidateCredentialsUsecase(userQueryRepository, passwordHasher);
    }

    public ValidateCredentialsDto execute(ValidateCredentialsInputDto input) throws SystemException {
        Email email = Email.create(input.email());
        Password password = Password.create(input.password());

        Optional<UserCredentialReadModel> credentials = this.userQueryRepository.findCredentialsByEmail(email);

        if(credentials.isEmpty()){
            throw new ApplicationException("Email or password is incorrect", ValidateCredentialsUsecase.class.getSimpleName(), "Invalid Arguments", );
        }


        return new ValidateCredentialsDto();
    }
}
