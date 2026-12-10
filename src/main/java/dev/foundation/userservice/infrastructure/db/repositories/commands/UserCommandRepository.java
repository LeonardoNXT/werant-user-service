package dev.foundation.userservice.infrastructure.db.repositories.commands;

import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.ValueObjectException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.entities.UserEntity;
import dev.foundation.userservice.infrastructure.db.mappers.OutboxMapper;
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

public class UserCommandRepository extends Repository implements UserCommandRepositoryPort {

    protected UserCommandRepository(EntityManager entityManager) {
        super(entityManager);
    }

    public static UserCommandRepository create(EntityManager entityManager) {
        return new UserCommandRepository(entityManager);
    }

    @Override
    public Optional<User> findById(UUID id) throws InfrastructureException, ValueObjectException {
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
                ExceptionType.INTERNAL_SERVER_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Override
    @Transactional(rollbackFor = SystemException.class)
    public void persist(User user, List<Outbox> outboxes) throws InfrastructureException {

        UserEntity userEntity = UserMapper.toOrm(user);

        List<OutboxEntity> outboxEntities = outboxes.stream().map(OutboxMapper::toOrm).toList();

        try {
            entityManager.persist(userEntity);

            outboxEntities.forEach(entityManager::persist);

            entityManager.flush();

        } catch (ConstraintViolationException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_CONFLICT,
                ExceptionType.CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (EntityExistsException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_ALREADY_EXISTS,
                ExceptionType.CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                ExceptionType.INTERNAL_SERVER_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Override
    @Transactional(rollbackFor = SystemException.class)
    public User save(
        User user,
        List<Outbox> outboxes
    ) throws InfrastructureException, ValueObjectException {

        UserEntity userEntity = UserMapper.toOrm(user);

        List<OutboxEntity> outboxEntities = outboxes.stream().map(OutboxMapper::toOrm).toList();

        try {
            UserEntity entitySaved = entityManager.merge(userEntity);

            outboxEntities.forEach(entityManager::persist);

            entityManager.flush();

            return UserMapper.toDomain(entitySaved);

        } catch (OptimisticLockException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.OPTIMISTIC_LOCK_CONFLICT,
                ExceptionType.CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (EntityExistsException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.RESOURCE_ALREADY_EXISTS,
                ExceptionType.CONFLICT,
                UserCommandRepository.class,
                e
            );
        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );
        } catch (ValueObjectException e) {
            throw e;
        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                ExceptionType.INTERNAL_SERVER_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }

    @Override
    @Transactional(rollbackFor = SystemException.class)
    public void delete(UUID id, List<Outbox> outboxes) throws InfrastructureException {

        List<OutboxEntity> outboxEntities = outboxes.stream().map(OutboxMapper::toOrm).toList();

        try {
            UserEntity reference = entityManager.getReference(UserEntity.class, id);

            entityManager.remove(reference);

            outboxEntities.forEach(entityManager::persist);

        } catch (IllegalArgumentException e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT,
                UserCommandRepository.class,
                e
            );

        } catch (Exception e) {
            throw exception(
                e.getMessage(),
                ViolationEnum.PERSISTENCE_ERROR,
                ExceptionType.INTERNAL_SERVER_ERROR,
                UserCommandRepository.class,
                e
            );
        }
    }
}
