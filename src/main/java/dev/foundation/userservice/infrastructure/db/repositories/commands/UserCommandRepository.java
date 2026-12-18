package dev.foundation.userservice.infrastructure.db.repositories.commands;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.entities.UserEntity;
import dev.foundation.userservice.infrastructure.db.mappers.UserMapper;
import dev.foundation.userservice.infrastructure.db.repositories.Repository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserCommandRepository extends Repository {

    protected UserCommandRepository(EntityManager entityManager) {
        super(entityManager);
    }

    public static UserCommandRepository create(EntityManager entityManager) {
        return new UserCommandRepository(entityManager);
    }

    public Optional<User> findById(UUID id) throws InfrastructureException, DomainException {
        try {
            UserEntity userEntity = this.entityManager.find(UserEntity.class, id);

            if (userEntity == null) {
                return Optional.empty();
            }

            User user = UserMapper.toDomain(userEntity);

            return Optional.of(user);
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Transactional(rollbackFor = SystemException.class)
    public void persist(
        User user,
        List<OutboxEntity> outboxEntities
    ) throws InfrastructureException {

        try {
            UserEntity userEntity = UserMapper.toOrm(user);

            entityManager.persist(userEntity);
            persistOutboxEntities(outboxEntities);

            entityManager.flush();

        } catch (ConstraintViolationException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (EntityExistsException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_ALREADY_EXISTS,
                UserCommandRepository.class,
                e
            );
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Transactional(rollbackFor = SystemException.class)
    public User save(
        User user,
        List<OutboxEntity> outboxEntities
    ) throws InfrastructureException, DomainException {

        try {
            UserEntity userEntity = UserMapper.toOrm(user);

            UserEntity entitySaved = entityManager.merge(userEntity);
            persistOutboxEntities(outboxEntities);

            entityManager.flush();

            return UserMapper.toDomain(entitySaved);

        } catch (OptimisticLockException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.OPTIMISTIC_LOCK_CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (EntityExistsException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_ALREADY_EXISTS,
                UserCommandRepository.class,
                e
            );
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        } catch (DomainException e) {
            throw e;
        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Transactional(rollbackFor = SystemException.class)
    public void delete(
        UUID id,
        List<OutboxEntity> outboxEntities
    ) throws InfrastructureException {

        try {
            UserEntity reference = entityManager.getReference(UserEntity.class, id);

            entityManager.remove(reference);
            persistOutboxEntities(outboxEntities);

            entityManager.flush();

        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );

        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    private void persistOutboxEntities(List<OutboxEntity> outboxEntities) {
        if (outboxEntities == null || outboxEntities.isEmpty()) {
            return;
        }
        outboxEntities.forEach(entityManager::persist);
    }
}
