package dev.foundation.userservice.infrastructure.db.repositories.queries;

import dev.foundation.userservice.application.ports.UserQueryRepositoryPort;
import dev.foundation.userservice.application.query.user.read_models.UserCredentialReadModel;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.ValueObjectException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import dev.foundation.userservice.infrastructure.db.mappers.projections.user.UserCredentialMapper;
import dev.foundation.userservice.infrastructure.db.projections.user.UserCredentialProjection;
import dev.foundation.userservice.infrastructure.db.repositories.Repository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NonUniqueResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.QueryTimeoutException;

import java.util.Optional;

public class UserQueryRepository extends Repository implements UserQueryRepositoryPort {

    private UserQueryRepository(EntityManager entityManager) {
        super(entityManager);
    }

    public static UserQueryRepository create(EntityManager entityManager) {
        return new UserQueryRepository(entityManager);
    }

    @Override
    public Optional<UserCredentialReadModel> findCredentialsByEmail(
        Email email
    ) throws InfrastructureException {
        try {
            UserCredentialProjection projection = this.entityManager.createQuery(
                """
                    SELECT new dev.foundation.userservice.infrastructure.db.projections.user.UserCredentialProjection(
                        u.id,
                        u.email,
                        u.name,
                        u.password,
                        u.status
                    )
                    FROM UserEntity u
                    WHERE u.email = :email
                    """, UserCredentialProjection.class
            ).setParameter("email", email.value()).getSingleResultOrNull();

            return projection ==
                null ? Optional.empty() : Optional.of(UserCredentialMapper.toReadModel(projection));

        } catch (NonUniqueResultException | ValueObjectException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.DATA_INTEGRITY_VIOLATION,
                ExceptionType.INTERNAL_SERVER_ERROR,
                UserQueryRepository.class,
                e
            );
        } catch (QueryTimeoutException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.OPERATION_TIMEOUT,
                ExceptionType.TIME_OUT_ERROR,
                UserQueryRepository.class,
                e
            );
        } catch (PersistenceException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INTERNAL_ERROR,
                ExceptionType.INTERNAL_SERVER_ERROR,
                UserQueryRepository.class,
                e
            );
        }
    }
}