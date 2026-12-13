package dev.foundation.userservice.domain.entities;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.message.events.user.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class User extends AggregateRoot {
    private final UUID id;
    private final Name name;
    private final Username username;
    private final AccountStatus status;
    private final UserVersion version;
    private final Email email;
    private final PhoneNumber phoneNumber;
    private final HashedPassword password;
    private final UUID profilePictureId;
    private final boolean emailVerified;
    private final boolean numberVerified;
    private final Date createdAt;
    private final Date updatedAt;

    private User(
        UUID id,
        Name name,
        Username username,
        Email email,
        UserVersion version,
        PhoneNumber phoneNumber,
        AccountStatus status,
        HashedPassword password,
        UUID profilePictureId,
        boolean emailVerified,
        boolean numberVerified,
        Date createdAt,
        Date updatedAt
    ) {
        super();
        this.id = Objects.requireNonNull(id, "id");
        this.email = Objects.requireNonNull(email, "email");
        this.phoneNumber = phoneNumber;
        this.status = Objects.requireNonNull(status, "status");
        this.version = Objects.requireNonNull(version, "version");
        this.name = Objects.requireNonNull(name, "name");
        this.username = Objects.requireNonNull(username, "username");
        this.password = Objects.requireNonNull(password, "password");
        this.profilePictureId = profilePictureId;
        this.emailVerified = emailVerified;
        this.numberVerified = numberVerified;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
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
            AccountStatus.active(),
            password,
            profilePictureId,
            emailVerified,
            numberVerified,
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
        AccountStatus status,
        Email email,
        UserVersion version,
        PhoneNumber phoneNumber,
        HashedPassword password,
        UUID profilePictureId,
        boolean emailVerified,
        boolean numberVerified,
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
            status,
            password,
            profilePictureId,
            emailVerified,
            numberVerified,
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
        Date now
    ) throws DomainException {
        if (this.status.isBanned()) {
            this.exception("This user is already banned", ViolationEnum.INVALID_STATE);
        }

        AccountStatus bannedStatus = AccountStatus.banned(now, statusDeadlineAt);

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            bannedStatus,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.createdAt,
            now
        );
        user.addDomainEvents(BanUserEvent.create(eventId, user.id(), payload, now));
        return user;
    }

    public User suspend(
        Date statusDeadlineAt,
        UUID eventId,
        String payload,
        Date now
    ) throws DomainException {
        if (this.status.isSuspended()) {
            this.exception("User is already suspended", ViolationEnum.INVALID_STATE);
        }

        if (this.status.isBanned()) {
            this.exception("A banned user cannot be suspended.", ViolationEnum.INVALID_STATE);
        }

        AccountStatus suspendedStatus = AccountStatus.suspended(now, statusDeadlineAt);

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            suspendedStatus,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.createdAt,
            now
        );

        user.addDomainEvents(SuspendUserEvent.create(eventId, user.id(), payload, now));
        return user;
    }

    public User activate(UUID eventId, String payload, Date now) throws DomainException {
        if (this.status.isActive()) {
            this.exception("This user is already active", ViolationEnum.INVALID_STATE);
        }

        if (this.status.isBanned() && this.status.isDeadlineExpired(now)) {
            this.exception(
                "This user is permanently banned and cannot be reactivated.",
                ViolationEnum.INVALID_STATE
            );
        }

        AccountStatus activeStatus = AccountStatus.active(now);

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            activeStatus,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.createdAt,
            now
        );
        user.addDomainEvents(ReactivateUserEvent.create(eventId, user.id(), payload, now));
        return user;
    }

    public User deactivate(
        Date statusDeadlineAt,
        UUID eventId,
        String payload,
        Date now
    ) throws DomainException {
        if (this.status.isDeactivated()) {
            this.exception("This user is already deactivated", ViolationEnum.INVALID_STATE);
        }

        if (this.status.isSuspended()) {
            this.exception("A suspended user cannot be deactivated", ViolationEnum.INVALID_STATE);
        }

        if (this.status.isBanned()) {
            this.exception("A banned user cannot be deactivated", ViolationEnum.INVALID_STATE);
        }

        AccountStatus deactivatedStatus = AccountStatus.deactivated(now, statusDeadlineAt);

        User user = new User(
            this.id,
            this.name,
            this.username,
            this.email,
            this.version,
            this.phoneNumber,
            deactivatedStatus,
            this.password,
            this.profilePictureId,
            this.emailVerified,
            this.numberVerified,
            this.createdAt,
            now
        );
        user.addDomainEvents(DeactivateUserEvent.create(eventId, user.id(), payload, now));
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

    public AccountStatus status() {
        return this.status;
    }

    public Email email() {
        return this.email;
    }

    public Optional<PhoneNumber> phoneNumber() {
        return Optional.ofNullable(this.phoneNumber);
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

    public Date createdAt() {
        return this.createdAt;
    }

    public Date updatedAt() {
        return this.updatedAt;
    }

    private void exception(String message, ViolationEnum violation) throws DomainException {
        throw new DomainException(
            message,
            User.class.getSimpleName(),
            OriginResolver.callerMethod(),
            violation
        );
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
