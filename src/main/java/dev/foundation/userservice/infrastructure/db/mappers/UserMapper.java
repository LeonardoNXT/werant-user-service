package dev.foundation.userservice.infrastructure.db.mappers;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;
import dev.foundation.userservice.infrastructure.db.entities.UserEntity;

import java.util.LinkedHashMap;
import java.util.Map;

public class UserMapper {
    public static UserEntity toOrm(User user) {
        return UserEntity
            .builder()
            .id(user.id())
            .name(user.name().value())
            .username(user.username().value())
            .version(user.version().value())
            .email(user.contact().email().value())
            .phoneNumber(user.contact().phoneNumber().map(PhoneNumber::value).orElse(null))
            .password(user.password().value())
            .status(user.status().type().value())
            .emailVerified(user.contact().isEmailVerified())
            .numberVerified(user.contact().isPhoneNumberVerified())
            .profilePictureId(user.profilePictureId())
            .statusChangedAt(user.status().changedAt().map(Date::value).orElse(null))
            .statusDeadlineAt(user.status().deadlineAt().map(Date::value).orElse(null))
            .createdAt(user.createdAt().value())
            .updatedAt(user.updatedAt().value())
            .build();
    }

    public static User toDomain(UserEntity entity) throws DomainException, InfrastructureException {
        try {

            validateRequiredFields(entity);

            // required fields

            Name name = Name.create(entity.getName());
            Username username = Username.create(entity.getUsername());
            Email email = Email.create(entity.getEmail());
            HashedPassword password = HashedPassword.create(entity.getPassword());
            UserVersion version = UserVersion.create(entity.getVersion());
            Date createdAt = Date.create(entity.getCreatedAt().toString());
            Date updatedAt = Date.create(entity.getUpdatedAt().toString());

            // non required fields

            PhoneNumber phoneNumber = entity.getPhoneNumber() !=
                null ? PhoneNumber.create(entity.getPhoneNumber()) : null;

            Date statusChangedAt = entity.getStatusChangedAt() != null ? Date.create(entity
                .getStatusChangedAt()
                .toString()) : null;

            Date statusDeadlineAt = entity.getStatusDeadlineAt() != null ? Date.create(entity
                .getStatusDeadlineAt()
                .toString()) : null;

            AccountStatus status =
                AccountStatus.restore(entity.getStatus(), statusChangedAt, statusDeadlineAt);

            AccountContact contact = AccountContact.restore(
                email,
                phoneNumber,
                entity.isEmailVerified(),
                entity.isNumberVerified()
            );

            return User.restore(
                entity.getId(),
                name,
                username,
                status,
                contact,
                version,
                password,
                entity.getProfilePictureId(),
                createdAt,
                updatedAt
            );
        } catch (DomainException e) {
            throw new DomainException(
                e.getMessage(),
                "%s -> %s".formatted(UserMapper.class.getSimpleName(), e.locale()),
                OriginResolver.currentMethod(),
                ViolationEnum.DATA_INTEGRITY_VIOLATION
            );
        } catch (NullPointerException e) {
            throw new InfrastructureException(
                e.getMessage(),
                UserMapper.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INTERNAL_ERROR,
                e
            );
        }
    }

    private static void validateRequiredFields(UserEntity entity) throws InfrastructureException {

        Map<String, Object> fields = new LinkedHashMap<>();

        fields.put("id", entity.getId());
        fields.put("name", entity.getName());
        fields.put("username", entity.getUsername());
        fields.put("email", entity.getEmail());
        fields.put("password", entity.getPassword());
        fields.put("status", entity.getStatus());
        fields.put("version", entity.getVersion());
        fields.put("createdAt", entity.getCreatedAt());
        fields.put("updatedAt", entity.getUpdatedAt());

        for (var field : fields.entrySet()) {
            if (field.getValue() == null) {
                throw new InfrastructureException(
                    "Required UserEntity field '%s' is null.".formatted(field.getKey()),
                    UserMapper.class.getSimpleName(),
                    OriginResolver.currentMethod(),
                    ViolationEnum.DATA_INTEGRITY_VIOLATION
                );
            }
        }
    }
}
