package dev.foundation.userservice.domain.entities;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.enums.StatusEnum;
import dev.foundation.userservice.domain.message.events.user.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;
import java.util.UUID;

public class User extends AggregateRoot {
    private final UUID id;
    private final Name name;
    private final Username username;
    private final UserStatus status;
    private final UserVersion version;
    private final Email email;
    private final PhoneNumber phoneNumber;
    private final HashedPassword password;
    private final UUID profilePictureId;
    private final boolean emailVerified;
    private final boolean numberVerified;
    private final Date statusChangedAt;
    private final Date statusDeadlineAt;
    private final Date createdAt;
    private final Date updatedAt;

    private User(
        UUID id,
        Name name,
        Username username,
        Email email,
        UserVersion version,
        PhoneNumber phoneNumber,
        UserStatus status,
        HashedPassword password,
        UUID profilePictureId,
        boolean emailVerified,
        boolean numberVerified,
        Date statusChangedAt,
        Date statusDeadlineAt,
        Date createdAt,
        Date updatedAt
    ) {
        super();
        this.id = id;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.version = version;
        this.name = name;
        this.username = username;
        this.password = password;
        this.profilePictureId = profilePictureId;
        this.emailVerified = emailVerified;
        this.numberVerified = numberVerified;
        this.statusChangedAt = statusChangedAt;
        this.statusDeadlineAt = statusDeadlineAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static User create(
        UUID id,
        Name name,
        Username username,
        Email email,
        PhoneNumber phoneNumber,
        HashedPassword password,
        UUID profilePictureId,
        boolean emailVerified,
        boolean numberVerified,
        Date createdAt,
        Date updatedAt,
        UUID eventId
    ) throws DomainException {
        User user = new User(
            id,
            name,
            username,
            email,
            UserVersion.create(0),
            phoneNumber,
            UserStatus.create("active"),
            password,
            profilePictureId,
            emailVerified,
            numberVerified,
            null,
            null,
            createdAt,
            updatedAt
        );
        user.addDomainEvents(CreateUserEvent.create(eventId, user.id(), createdAt));
        return user;
    }

    public static User restore(
        UUID id,
        Name name,
        Username username,
        UserStatus userStatus,
        Email email,
        UserVersion version,
        PhoneNumber phoneNumber,
        HashedPassword password,
        UUID profilePictureId,
        boolean emailVerified,
        boolean numberVerified,
        Date statusChangedAt,
        Date statusDeadlineAt,
        Date createdAt,
        Date updatedAt
    ) {
        return new User(
            id,
            name,
            username,
            email,
            version,
            phoneNumber,
            userStatus,
            password,
            profilePictureId,
            emailVerified,
            numberVerified,
            statusChangedAt,
            statusDeadlineAt,
            createdAt,
            updatedAt
        );
    }

    public User changeEmail(Email email, UUID eventId, String payload, Date date) {
        User user = new User(
            this.id,
            this.name,
            this.username,
            email,
            this.version,
            this.phoneNumber,
            this.status,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.statusChangedAt,
            this.statusDeadlineAt,
            this.createdAt,
            date
        );
        user.addDomainEvents(ChangeEmailEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User changePhoneNumber(
        PhoneNumber phoneNumber,
        UUID eventId,
        String payload,
        Date date
    ) {
        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            phoneNumber,
            this.status,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.statusChangedAt,
            this.statusDeadlineAt,
            this.createdAt,
            date
        );
        user.addDomainEvents(ChangePhoneNumberEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User changePassword(HashedPassword password, UUID eventId, Date date) {
        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            this.status,
            password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.statusChangedAt,
            this.statusDeadlineAt,
            this.createdAt,
            date
        );
        user.addDomainEvents(ChangePasswordEvent.create(eventId, user.id(), date));
        return user;
    }

    public User changeUsername(Username username, UUID eventId, String payload, Date date) {
        User user = new User(
            this.id,
            this.name,
            username,
            this.email,
            this.version,
            this.phoneNumber,
            this.status,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.statusChangedAt,
            this.statusDeadlineAt,
            this.createdAt,
            date
        );
        user.addDomainEvents(ChangeUsernameEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User ban(
        Date statusDeadlineAt,
        UUID eventId,
        String payload,
        Date date
    ) throws DomainException {

        if (statusDeadlineAt == null) {
            this.exception(
                "A status deadline is required when banning a user.",
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT
            );
        }

        if (this.status.value().equals(StatusEnum.BANNED.name().toLowerCase())) {
            this.exception(
                "This user is already banned",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }


        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            UserStatus.create("banned"),
            this.password,
            this.profilePictureId,
            emailVerified,
            numberVerified,
            date,
            Objects.requireNonNull(statusDeadlineAt),
            createdAt,
            date
        );
        user.addDomainEvents(BanUserEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User suspend(
        Date statusDeadlineAt,
        UUID eventId,
        String payload,
        Date date
    ) throws DomainException {
        if (this.status.value().equals(StatusEnum.SUSPENDED.name().toLowerCase())) {
            this.exception(
                "User is already suspended",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        if (this.status().value().equals(StatusEnum.BANNED.name().toLowerCase())) {
            this.exception(
                "A banned user cannot be suspended.",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        if (statusDeadlineAt != null && !statusDeadlineAt.value().isAfter(date.value())) {
            this.exception(
                "The status deadline must be in the future.",
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT
            );
        }

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            UserStatus.create("suspended"),
            this.password,
            this.profilePictureId,
            emailVerified,
            numberVerified,
            date,
            statusDeadlineAt,
            createdAt,
            date
        );
        user.addDomainEvents(SuspendUserEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User activate(UUID eventId, String payload, Date date) throws DomainException {
        if (this.status.value().equals(StatusEnum.ACTIVE.name().toLowerCase())) {
            this.exception(
                "This user is already active",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        if (this.status.value().equals(StatusEnum.BANNED.name().toLowerCase()) &&
            this.statusDeadlineAt != null &&
            !date.value().isBefore(this.statusDeadlineAt.value())) {

            this.exception(
                "This user is permanently banned and cannot be reactivated.",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            UserStatus.create("active"),
            this.password,
            this.profilePictureId,
            emailVerified,
            numberVerified,
            date,
            null,
            createdAt,
            date
        );
        user.addDomainEvents(ActivateUserEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User deactivate(
        Date statusDeadlineAt,
        UUID eventId,
        String payload,
        Date date
    ) throws DomainException {
        if (statusDeadlineAt == null) {
            this.exception(
                "A status deadline is required when deactivating a user.",
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT
            );
        }

        if (!statusDeadlineAt.value().isAfter(date.value())) {
            this.exception(
                "The status deadline must be in the future.",
                ViolationEnum.INVALID_ARGUMENT,
                ExceptionType.INVALID_ARGUMENT
            );
        }


        if (this.status.value().equals(StatusEnum.DEACTIVATED.name().toLowerCase())) {
            this.exception(
                "This user is already deactivated",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        if (this.status.value().equals(StatusEnum.SUSPENDED.name().toLowerCase())) {
            this.exception(
                "A suspended user cannot be deactivated",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        if (this.status.value().equals(StatusEnum.BANNED.name().toLowerCase())) {
            this.exception(
                "A banned user cannot be deactivated",
                ViolationEnum.INVALID_STATE,
                ExceptionType.FAILED_PRECONDITION
            );
        }

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            UserStatus.create("deactivated"),
            this.password,
            this.profilePictureId,
            emailVerified,
            numberVerified,
            date,
            statusDeadlineAt,
            createdAt,
            date
        );
        user.addDomainEvents(DeactivateUserEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public UUID id() {
        return this.id;
    }

    public Name name() {
        return this.name;
    }

    public Username username() {
        return this.username;
    }

    public UserVersion version() {
        return this.version;
    }

    public UserStatus status() {
        return this.status;
    }

    public Email email() {
        return this.email;
    }

    public PhoneNumber phoneNumber() {
        return this.phoneNumber;
    }

    public HashedPassword password() {
        return this.password;
    }

    public UUID profilePictureId() {
        return this.profilePictureId;
    }

    public boolean emailVerified() {
        return this.emailVerified;
    }

    public boolean numberVerified() {
        return this.numberVerified;
    }

    public Date statusChangedAt() {
        return this.statusChangedAt;
    }

    public Date statusDeadlineAt() {
        return this.statusDeadlineAt;
    }

    public Date createdAt() {
        return this.createdAt;
    }

    public Date updatedAt() {
        return this.updatedAt;
    }

    private void exception(
        String message,
        ViolationEnum violation,
        int code
    ) throws DomainException {
        throw new DomainException(message, User.class.getSimpleName(), violation, code);
    }

    @Override
    public boolean equals(Object u) {
        if (u == this)
            return true;
        if (!(u instanceof User user))
            return false;
        return this.id().equals(user.id());
    }

    @Override
    public int hashCode() {
        return this.id().hashCode();
    }
}
