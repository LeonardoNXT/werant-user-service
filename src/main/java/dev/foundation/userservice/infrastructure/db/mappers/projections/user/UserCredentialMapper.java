package dev.foundation.userservice.infrastructure.db.mappers.projections.user;

import dev.foundation.userservice.application.query.user.read_models.UserCredentialReadModel;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.domain.value_objects.HashedPassword;
import dev.foundation.userservice.domain.value_objects.Name;
import dev.foundation.userservice.domain.value_objects.UserStatus;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.infrastructure.db.projections.user.UserCredentialProjection;

public abstract class UserCredentialMapper {
    public static UserCredentialReadModel toReadModel(UserCredentialProjection projection) throws DomainException {
        try {
            return new UserCredentialReadModel(
                projection.id(),
                Email.create(projection.email()),
                Name.create(projection.name()),
                HashedPassword.create(projection.password()),
                UserStatus.create(projection.status())
            );
        } catch (DomainException e) {
            throw new DomainException(
                e.getMessage(),
                UserCredentialMapper.class.getSimpleName(),
                OriginResolver.currentMethod()
            );
        }
    }
}
