package dev.foundation.userservice.infrastructure.db.mappers.projections.user;

import dev.foundation.userservice.application.query.user.read_models.UserCredentialReadModel;
import dev.foundation.userservice.domain.value_objects.AccountStatus;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.domain.value_objects.HashedPassword;
import dev.foundation.userservice.domain.value_objects.Name;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.infrastructure.db.projections.user.UserCredentialProjection;

public abstract class UserCredentialMapper {
    public static UserCredentialReadModel toReadModel(UserCredentialProjection projection) throws DomainException {
        try {
            Date statusChangedAt = projection.statusChangedAt() != null
                ? Date.create(projection.statusChangedAt().toString())
                : null;
            Date statusDeadlineAt = projection.statusDeadlineAt() != null
                ? Date.create(projection.statusDeadlineAt().toString())
                : null;

            return new UserCredentialReadModel(
                projection.id(),
                Email.create(projection.email()),
                Name.create(projection.name()),
                HashedPassword.create(projection.password()),
                AccountStatus.restore(projection.status(), statusChangedAt, statusDeadlineAt)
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
