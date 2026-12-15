package dev.foundation.userservice.domain.entities;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.message.actions.UserActionsEnum;
import dev.foundation.userservice.domain.events.entities.*;
import dev.foundation.userservice.domain.events.entities.payloads.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;
import java.util.UUID;

public class User extends AggregateRoot {
    private final UUID id;
    private final Name name;
    private final Username username;
    private final AccountStatus status;
    private final UserVersion version;
    private final AccountContact contact;
    private final HashedPassword password;
    private final UUID profilePictureId;
    private final Date createdAt;
    private final Date updatedAt;

    private User(
        UUID id,
        Name name,
        Username username,
        AccountContact contact,
        UserVersion version,
        AccountStatus status,
        HashedPassword password,
        UUID profilePictureId,
        Date createdAt,
        Date updatedAt
    ) {
        super();
        this.id = Objects.requireNonNull(id, "id");
        this.contact = Objects.requireNonNull(contact, "contact");
        this.status = Objects.requireNonNull(status, "status");
        this.version = Objects.requireNonNull(version, "version");
        this.name = Objects.requireNonNull(name, "name");
        this.username = Objects.requireNonNull(username, "username");
        this.password = Objects.requireNonNull(password, "password");
        this.profilePictureId = profilePictureId;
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
        Date createdAt,
        Date updatedAt,
        UUID eventId
    ) throws DomainException {
        User user = new User(
            id,
            name,
            username,
            AccountContact.create(email, phoneNumber),
            UserVersion.create(0),
            AccountStatus.active(),
            password,
            profilePictureId,
            createdAt,
            updatedAt
        );

        user.addDomainAction(UserActionsEnum.NOTIFY_USER_CREATION);
        user.addDomainEvent(CreateUserEvent.create(eventId, user.id(), createdAt));
        
        return user;
    }

    public static User restore(
        UUID id,
        Name name,
        Username username,
        AccountStatus status,
        AccountContact contact,
        UserVersion version,
        HashedPassword password,
        UUID profilePictureId,
        Date createdAt,
        Date updatedAt
    ) {
        return new User(
            id,
            name,
            username,
            contact,
            version,
            status,
            password,
            profilePictureId,
            createdAt,
            updatedAt
        );
    }

    public User changeEmail(
        Email email,
        UUID eventId,
        ChangeEmailEventPayload payload,
        Date date
    ) throws DomainException {
        AccountContact updatedContact = this.contact.changeEmail(email);

        User user = new User(
            this.id,
            this.name,
            this.username,
            updatedContact,
            this.version,
            this.status,
            this.password,
            this.profilePictureId,
            this.createdAt,
            date
        );

        user.recoverAllDomainEvents(this.allDomainEvents());
        user.recoverAllDomainActions(this.allDomainActions());

        user.addDomainAction(UserActionsEnum.NOTIFY_EMAIL_CHANGING);
        user.addDomainEvent(ChangeEmailEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User changePhoneNumber(
        PhoneNumber phoneNumber,
        UUID eventId,
        ChangePhoneNumberEventPayload payload,
        Date date
    ) throws DomainException {
        AccountContact updatedContact = this.contact.changePhoneNumber(phoneNumber);

        User user = new User(
            this.id,
            this.name,
            this.username,
            updatedContact,
            this.version,
            this.status,
            this.password,
            this.profilePictureId,
            this.createdAt,
            date
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainAction(UserActionsEnum.NOTIFY_PHONE_NUMBER_CHANGING);
        user.addDomainEvent(ChangePhoneNumberEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User changePassword(HashedPassword password, UUID eventId, Date date) {
        User user = new User(
            this.id,
            this.name,
            this.username,
            this.contact,
            this.version,
            this.status,
            password,
            this.profilePictureId,
            this.createdAt,
            date
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainAction(UserActionsEnum.NOTIFY_PASSWORD_CHANGING);
        user.addDomainEvent(ChangePasswordEvent.create(eventId, user.id(), date));
        return user;
    }

    public User changeUsername(
        Username username,
        UUID eventId,
        ChangeUsernameEventPayload payload,
        Date date
    ) {
        User user = new User(
            this.id,
            this.name,
            username,
            this.contact,
            this.version,
            this.status,
            this.password,
            this.profilePictureId,
            this.createdAt,
            date
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainEvent(ChangeUsernameEvent.create(eventId, user.id(), payload, date));
        return user;
    }

    public User ban(
        Date statusDeadlineAt,
        UUID eventId,
        BanUserEventPayload payload,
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
            this.contact,
            this.version,
            bannedStatus,
            this.password,
            this.profilePictureId,
            this.createdAt,
            now
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainAction(UserActionsEnum.NOTIFY_ACCOUNT_BANISHMENT);
        user.addDomainEvent(BanUserEvent.create(eventId, user.id(), payload, now));
        return user;
    }

    public User suspend(
        Date statusDeadlineAt,
        UUID eventId,
        SuspendUserEventPayload payload,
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
            this.contact,
            this.version,
            suspendedStatus,
            this.password,
            this.profilePictureId,
            this.createdAt,
            now
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainAction(UserActionsEnum.NOTIFY_ACCOUNT_SUSPENSION);
        user.addDomainEvent(SuspendUserEvent.create(eventId, user.id(), payload, now));
        return user;
    }

    public User activate(
        UUID eventId,
        ReactivateUserEventPayload payload,
        Date now
    ) throws DomainException {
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
            this.contact,
            this.version,
            activeStatus,
            this.password,
            this.profilePictureId,
            this.createdAt,
            now
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainAction(UserActionsEnum.NOTIFY_ACCOUNT_REACTIVATION);
        user.addDomainEvent(ReactivateUserEvent.create(eventId, user.id(), payload, now));
        return user;
    }

    public User deactivate(
        Date statusDeadlineAt,
        UUID eventId,
        DeactivateUserEventPayload payload,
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
            this.contact,
            this.version,
            deactivatedStatus,
            this.password,
            this.profilePictureId,
            this.createdAt,
            now
        );

        user.recoverAllDomainActions(this.allDomainActions());
        user.recoverAllDomainEvents(this.allDomainEvents());

        user.addDomainAction(UserActionsEnum.NOTIFY_ACCOUNT_DEACTIVATION);
        user.addDomainEvent(DeactivateUserEvent.create(eventId, user.id(), payload, now));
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

    public AccountContact contact() {
        return this.contact;
    }

    public HashedPassword password() {
        return this.password;
    }

    public UUID profilePictureId() {
        return this.profilePictureId;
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
