package dev.foundation.userservice.domain.usecases;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.enums.StatusEnum;
import dev.foundation.userservice.domain.message.DomainEvent;
import dev.foundation.userservice.domain.message.events.user.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private static final String PAYLOAD = "{}";

    private static final String CREATED_AT = "2026-12-01T00:00:00Z";
    private static final String UPDATED_AT = "2026-12-01T00:00:00Z";
    private static final String NEXT_UPDATE = "2026-12-02T00:00:00Z";
    private static final String VALID_DEADLINE = "2027-01-15T00:00:00Z";

    private User createUser() throws DomainException {
        return User.create(
            UUID.randomUUID(),
            Name.create("Leonardo Silva"),
            Username.create("leonardo"),
            Email.create("leo@email.com"),
            PhoneNumber.create("21999999999"),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            false,
            false,
            Date.create(CREATED_AT),
            Date.create(UPDATED_AT),
            UUID.randomUUID()
        );
    }

    private User restoreUser(UUID id) throws DomainException {
        return User.restore(
            id,
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.active(),
            Email.create("leo@email.com"),
            UserVersion.create(1),
            PhoneNumber.create("21999999999"),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            false,
            false,
            Date.create(CREATED_AT),
            Date.create(UPDATED_AT)
        );
    }

    @Test
    void shouldCreateUser() throws DomainException {
        User user = createUser();

        assertNotNull(user);
    }

    @Test
    void shouldCreateUserWithActiveStatus() throws DomainException {
        User user = createUser();

        assertEquals(StatusEnum.ACTIVE, user.status().type());
        assertEquals("active", user.status().type().value());
        assertEquals(Optional.empty(), user.status().changedAt());
        assertEquals(Optional.empty(), user.status().deadlineAt());
    }

    @Test
    void shouldPreserveProvidedValuesWhenCreatingUser() throws DomainException {
        UUID id = UUID.randomUUID();
        UUID profilePictureId = UUID.randomUUID();

        Name name = Name.create("Leonardo Silva");
        Username username = Username.create("leonardox");
        Email email = Email.create("leo@email.com");
        PhoneNumber phoneNumber = PhoneNumber.create("21999999999");
        HashedPassword password = HashedPassword.create("$2a$10$hashedpassword");
        Date createdAt = Date.create(CREATED_AT);
        Date updatedAt = Date.create(UPDATED_AT);

        User user = User.create(
            id,
            name,
            username,
            email,
            phoneNumber,
            password,
            profilePictureId,
            true,
            false,
            createdAt,
            updatedAt,
            UUID.randomUUID()
        );

        assertEquals(id, user.id());
        assertEquals(name, user.name());
        assertEquals(username, user.username());
        assertEquals(email, user.email());
        assertEquals(Optional.of(phoneNumber), user.phoneNumber());
        assertEquals(password, user.password());
        assertEquals(profilePictureId, user.profilePictureId());
        assertTrue(user.emailVerified());
        assertFalse(user.numberVerified());
        assertEquals(createdAt, user.createdAt());
        assertEquals(updatedAt, user.updatedAt());
    }

    @Test
    void shouldCreateCreateUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Date createdAt = Date.create(CREATED_AT);

        User user = User.create(
            userId,
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            Email.create("leo@email.com"),
            PhoneNumber.create("21999999999"),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            false,
            false,
            createdAt,
            Date.create(UPDATED_AT),
            eventId
        );

        assertEquals(1, user.allDomainEvents().size());

        DomainEvent event = user.allDomainEvents().getFirst();

        assertInstanceOf(CreateUserEvent.class, event);
        assertEquals(eventId, event.eventId());
        assertEquals(userId, event.aggregateId());
        assertEquals(createdAt, event.occurredAt());
    }

    @Test
    void shouldRestoreUser() throws DomainException {
        UUID id = UUID.randomUUID();

        User user = restoreUser(id);

        assertNotNull(user);
        assertEquals(id, user.id());
    }

    @Test
    void shouldRestoreUserWithProvidedStatus() throws DomainException {
        Date changedAt = Date.create(CREATED_AT);
        Date deadlineAt = Date.create(VALID_DEADLINE);

        User user = User.restore(
            UUID.randomUUID(),
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.restore(StatusEnum.BANNED, changedAt, deadlineAt),
            Email.create("leo@email.com"),
            UserVersion.create(1),
            PhoneNumber.create("21999999999"),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            false,
            false,
            Date.create(CREATED_AT),
            Date.create(UPDATED_AT)
        );

        assertEquals(StatusEnum.BANNED, user.status().type());
        assertEquals(Optional.of(changedAt), user.status().changedAt());
        assertEquals(Optional.of(deadlineAt), user.status().deadlineAt());
    }

    @Test
    void shouldRestoreUserWithoutDomainEvents() throws DomainException {
        User user = restoreUser(UUID.randomUUID());

        assertTrue(user.allDomainEvents().isEmpty());
    }

    @Test
    void shouldChangeEmail() throws DomainException {
        User original = createUser();

        Email newEmail = Email.create("new@email.com");
        Date date = Date.create(NEXT_UPDATE);

        User updated = original.changeEmail(newEmail, UUID.randomUUID(), PAYLOAD, date);

        assertEquals(newEmail, updated.email());
        assertEquals(date, updated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenChangingEmail() throws DomainException {
        User original = createUser();

        Email originalEmail = original.email();

        User updated = original.changeEmail(
            Email.create("new@email.com"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalEmail, original.email());
        assertNotEquals(original.email(), updated.email());
    }

    @Test
    void shouldPreserveOtherValuesWhenChangingEmail() throws DomainException {
        User original = createUser();

        User updated = original.changeEmail(
            Email.create("new@email.com"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
        assertEquals(original.name(), updated.name());
        assertEquals(original.username(), updated.username());
        assertEquals(original.status(), updated.status());
        assertEquals(original.phoneNumber(), updated.phoneNumber());
        assertEquals(original.password(), updated.password());
        assertEquals(original.profilePictureId(), updated.profilePictureId());
        assertEquals(original.emailVerified(), updated.emailVerified());
        assertEquals(original.numberVerified(), updated.numberVerified());
        assertEquals(original.createdAt(), updated.createdAt());
    }

    @Test
    void shouldCreateChangeEmailDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User updated =
            createUser().changeEmail(Email.create("new@email.com"), eventId, PAYLOAD, date);

        assertEquals(1, updated.allDomainEvents().size());

        DomainEvent event = updated.allDomainEvents().getFirst();

        assertInstanceOf(ChangeEmailEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(updated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    // =========================================================
    // Change Phone Number
    // =========================================================

    @Test
    void shouldChangePhoneNumber() throws DomainException {
        User original = createUser();

        PhoneNumber newPhoneNumber = PhoneNumber.create("21979818980");
        Date date = Date.create(NEXT_UPDATE);

        User updated = original.changePhoneNumber(newPhoneNumber, UUID.randomUUID(), PAYLOAD, date);

        assertEquals(Optional.of(newPhoneNumber), updated.phoneNumber());
        assertEquals(date, updated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenChangingPhoneNumber() throws DomainException {
        User original = createUser();

        Optional<PhoneNumber> originalPhoneNumber = original.phoneNumber();

        User updated = original.changePhoneNumber(
            PhoneNumber.create("21979818980"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalPhoneNumber, original.phoneNumber());
        assertNotEquals(original.phoneNumber(), updated.phoneNumber());
    }

    @Test
    void shouldPreserveOtherValuesWhenChangingPhoneNumber() throws DomainException {
        User original = createUser();

        User updated = original.changePhoneNumber(
            PhoneNumber.create("21979818980"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
        assertEquals(original.name(), updated.name());
        assertEquals(original.username(), updated.username());
        assertEquals(original.status(), updated.status());
        assertEquals(original.email(), updated.email());
        assertEquals(original.password(), updated.password());
        assertEquals(original.profilePictureId(), updated.profilePictureId());
        assertEquals(original.emailVerified(), updated.emailVerified());
        assertEquals(original.numberVerified(), updated.numberVerified());
        assertEquals(original.createdAt(), updated.createdAt());
    }

    @Test
    void shouldCreateChangePhoneNumberDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User updated = createUser().changePhoneNumber(
            PhoneNumber.create("21979818980"),
            eventId,
            PAYLOAD,
            date
        );

        assertEquals(1, updated.allDomainEvents().size());

        DomainEvent event = updated.allDomainEvents().getFirst();

        assertInstanceOf(ChangePhoneNumberEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(updated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldChangePassword() throws DomainException {
        User original = createUser();

        HashedPassword newPassword = HashedPassword.create("$2a$10$newhashedpassword");
        Date date = Date.create(NEXT_UPDATE);

        User updated = original.changePassword(newPassword, UUID.randomUUID(), date);

        assertEquals(newPassword, updated.password());
        assertEquals(date, updated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenChangingPassword() throws DomainException {
        User original = createUser();

        HashedPassword originalPassword = original.password();

        User updated = original.changePassword(
            HashedPassword.create("$2a$10$newhashedpassword"),
            UUID.randomUUID(),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalPassword, original.password());
        assertNotEquals(original.password(), updated.password());
    }

    @Test
    void shouldCreateChangePasswordDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User updated =
            createUser().changePassword(
                HashedPassword.create("$2a$10$newhashedpassword"),
                eventId,
                date
            );

        assertEquals(1, updated.allDomainEvents().size());

        DomainEvent event = updated.allDomainEvents().getFirst();

        assertInstanceOf(ChangePasswordEvent.class, event);
        assertEquals(eventId, event.eventId());
        assertEquals(updated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldChangeUsername() throws DomainException {
        User original = createUser();

        Username newUsername = Username.create("newuserx");
        Date date = Date.create(NEXT_UPDATE);

        User updated = original.changeUsername(newUsername, UUID.randomUUID(), PAYLOAD, date);

        assertEquals(newUsername, updated.username());
        assertEquals(date, updated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenChangingUsername() throws DomainException {
        User original = createUser();

        Username originalUsername = original.username();

        User updated = original.changeUsername(
            Username.create("newuserx"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalUsername, original.username());
        assertNotEquals(original.username(), updated.username());
    }

    @Test
    void shouldCreateChangeUsernameDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User updated =
            createUser().changeUsername(Username.create("newuserx"), eventId, PAYLOAD, date);

        assertEquals(1, updated.allDomainEvents().size());

        DomainEvent event = updated.allDomainEvents().getFirst();

        assertInstanceOf(ChangeUsernameEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(updated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldBanUser() throws DomainException {
        User original = createUser();

        Date date = Date.create(NEXT_UPDATE);
        Date deadline = Date.create(VALID_DEADLINE);

        User banned = original.ban(deadline, UUID.randomUUID(), PAYLOAD, date);

        assertEquals(StatusEnum.BANNED, banned.status().type());
        assertEquals(Optional.of(date), banned.status().changedAt());
        assertEquals(Optional.of(deadline), banned.status().deadlineAt());
        assertEquals(date, banned.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenBanning() throws DomainException {
        User original = createUser();

        User banned = original.ban(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(StatusEnum.ACTIVE, original.status().type());
        assertEquals(StatusEnum.BANNED, banned.status().type());
    }

    @Test
    void shouldCreateBanUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User banned = createUser().ban(Date.create(VALID_DEADLINE), eventId, PAYLOAD, date);

        assertEquals(1, banned.allDomainEvents().size());

        DomainEvent event = banned.allDomainEvents().getFirst();

        assertInstanceOf(BanUserEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(banned.id(), event.aggregateId());
    }

    @Test
    void shouldSuspendUser() throws DomainException {
        User original = createUser();

        Date date = Date.create(NEXT_UPDATE);
        Date deadline = Date.create(VALID_DEADLINE);

        User suspended = original.suspend(deadline, UUID.randomUUID(), PAYLOAD, date);

        assertEquals(StatusEnum.SUSPENDED, suspended.status().type());
        assertEquals(Optional.of(date), suspended.status().changedAt());
        assertEquals(Optional.of(deadline), suspended.status().deadlineAt());
        assertEquals(date, suspended.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenSuspending() throws DomainException {
        User original = createUser();

        User suspended = original.suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(StatusEnum.ACTIVE, original.status().type());
        assertEquals(StatusEnum.SUSPENDED, suspended.status().type());
    }

    @Test
    void shouldCreateSuspendUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User suspended = createUser().suspend(Date.create(VALID_DEADLINE), eventId, PAYLOAD, date);

        assertEquals(1, suspended.allDomainEvents().size());

        DomainEvent event = suspended.allDomainEvents().getFirst();

        assertInstanceOf(SuspendUserEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(suspended.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldActivateUser() throws DomainException {
        User original = createUser().suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );
        Date reactivatedAt = Date.create("2026-12-03T00:00:00Z");

        User activated = original.activate(UUID.randomUUID(), PAYLOAD, reactivatedAt);

        assertEquals(StatusEnum.ACTIVE, activated.status().type());
        assertEquals(Optional.of(reactivatedAt), activated.status().changedAt());
        assertEquals(Optional.empty(), activated.status().deadlineAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenActivating() throws DomainException {
        User original = createUser().suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        User activated =
            original.activate(UUID.randomUUID(), PAYLOAD, Date.create("2026-12-03T00:00:00Z"));

        assertEquals(StatusEnum.SUSPENDED, original.status().type());
        assertEquals(StatusEnum.ACTIVE, activated.status().type());
    }

    @Test
    void shouldCreateActivateUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date reactivatedAt = Date.create("2026-12-03T00:00:00Z");

        User suspended = createUser().suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );
        User activated = suspended.activate(eventId, PAYLOAD, reactivatedAt);

        assertEquals(1, activated.allDomainEvents().size());

        DomainEvent event = activated.allDomainEvents().getFirst();

        assertInstanceOf(ReactivateUserEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(activated.id(), event.aggregateId());
        assertEquals(reactivatedAt, event.occurredAt());
    }

    @Test
    void shouldDeactivateUser() throws DomainException {
        User original = createUser();

        Date date = Date.create(NEXT_UPDATE);
        Date deadline = Date.create(VALID_DEADLINE);

        User deactivated = original.deactivate(deadline, UUID.randomUUID(), PAYLOAD, date);

        assertEquals(StatusEnum.DEACTIVATED, deactivated.status().type());
        assertEquals(Optional.of(date), deactivated.status().changedAt());
        assertEquals(Optional.of(deadline), deactivated.status().deadlineAt());
        assertEquals(date, deactivated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenDeactivating() throws DomainException {
        User original = createUser();

        User deactivated = original.deactivate(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(StatusEnum.ACTIVE, original.status().type());
        assertEquals(StatusEnum.DEACTIVATED, deactivated.status().type());
    }

    @Test
    void shouldCreateDeactivateUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);

        User deactivated = createUser().deactivate(
            Date.create(VALID_DEADLINE),
            eventId,
            PAYLOAD,
            date
        );

        assertEquals(1, deactivated.allDomainEvents().size());

        DomainEvent event = deactivated.allDomainEvents().getFirst();

        assertInstanceOf(DeactivateUserEvent.class, event);
        assertEquals(PAYLOAD, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(deactivated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldConsiderUsersWithSameIdEquals() throws DomainException {
        UUID id = UUID.randomUUID();

        User first = restoreUser(id);

        User second = User.restore(
            id,
            Name.create("Another Name"),
            Username.create("anotherx"),
            AccountStatus.restore(
                StatusEnum.BANNED,
                Date.create("2026-12-02T00:00:00Z"),
                Date.create(VALID_DEADLINE)
            ),
            Email.create("second@email.com"),
            UserVersion.create(1),
            PhoneNumber.create("21 97981-8980"),
            HashedPassword.create("another-hash"),
            null,
            true,
            true,
            Date.create("2026-12-02T00:00:00Z"),
            Date.create("2026-12-02T00:00:00Z")
        );

        assertEquals(first, second);
    }

    @Test
    void shouldConsiderUsersWithDifferentIdNotEquals() throws DomainException {
        User first = createUser();
        User second = createUser();

        assertNotEquals(first, second);
    }

    @Test
    void shouldConsiderSameObjectEquals() throws DomainException {
        User user = createUser();

        assertEquals(user, user);
    }

    @Test
    void shouldNotConsiderNullEquals() throws DomainException {
        User user = createUser();

        assertNotEquals(null, user);
    }

    @Test
    void shouldNotConsiderDifferentTypeEquals() throws DomainException {
        User user = createUser();

        assertNotEquals("user", user);
    }

    @Test
    void shouldHaveSameHashCodeWhenUsersHaveSameId() throws DomainException {
        UUID id = UUID.randomUUID();

        User first = restoreUser(id);

        User second = User.restore(
            id,
            Name.create("Another Name"),
            Username.create("anotherx"),
            AccountStatus.restore(
                StatusEnum.BANNED,
                Date.create("2026-12-02T00:00:00Z"),
                Date.create(VALID_DEADLINE)
            ),
            Email.create("second@email.com"),
            UserVersion.create(1),
            PhoneNumber.create("21 979818980"),
            HashedPassword.create("another-hash"),
            null,
            true,
            true,
            Date.create("2026-12-02T00:00:00Z"),
            Date.create("2026-12-02T00:00:00Z")
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldPreserveUserIdWhenChangingEmail() throws DomainException {
        User original = createUser();

        User updated = original.changeEmail(
            Email.create("new@email.com"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
    }

    @Test
    void shouldPreserveUserIdWhenChangingPassword() throws DomainException {
        User original = createUser();

        User updated = original.changePassword(
            HashedPassword.create("new-hash"),
            UUID.randomUUID(),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
    }

    @Test
    void shouldPreserveUserIdWhenChangingUsername() throws DomainException {
        User original = createUser();

        User updated = original.changeUsername(
            Username.create("newuserx"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
    }

    @Test
    void shouldPreserveUserIdWhenChangingPhoneNumber() throws DomainException {
        User original = createUser();

        User updated = original.changePhoneNumber(
            PhoneNumber.create("21979818980"),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
    }

    @Test
    void shouldPreserveUserIdWhenChangingStatus() throws DomainException {
        User original = createUser();

        User banned = original.ban(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            PAYLOAD,
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), banned.id());
    }
}
