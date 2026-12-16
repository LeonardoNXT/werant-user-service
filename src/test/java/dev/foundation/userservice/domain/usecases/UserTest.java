package dev.foundation.userservice.domain.usecases;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.enums.StatusEnum;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.*;
import dev.foundation.userservice.domain.events.entities.payloads.*;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.errors.DomainException;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private static final UUID ACTOR_ID = UUID.randomUUID();
    private static final String REASON = "administrative action";

    private static final String CREATED_AT = "2026-12-01T00:00:00Z";
    private static final String UPDATED_AT = "2026-12-01T00:00:00Z";
    private static final String NEXT_UPDATE = "2026-12-02T00:00:00Z";
    private static final String VALID_DEADLINE = "2027-01-15T00:00:00Z";

    private ChangeEmailEventPayload changeEmailPayload(User user) {
        return new ChangeEmailEventPayload(ACTOR_ID, user.id(), REASON);
    }

    private ChangePhoneNumberEventPayload changePhonePayload(User user) {
        return new ChangePhoneNumberEventPayload(ACTOR_ID, user.id(), REASON);
    }

    private ChangeUsernameEventPayload changeUsernamePayload(User user) {
        return new ChangeUsernameEventPayload(ACTOR_ID, user.id(), REASON);
    }

    private BanUserEventPayload banPayload(User user) {
        return new BanUserEventPayload(ACTOR_ID, user.id(), REASON);
    }

    private SuspendUserEventPayload suspendPayload(User user) {
        return new SuspendUserEventPayload(ACTOR_ID, user.id(), REASON);
    }

    private ReactivateUserEventPayload reactivatePayload(User user) {
        return new ReactivateUserEventPayload(
            ACTOR_ID,
            user.id(),
            user.status().type().value(),
            REASON
        );
    }

    private DeactivateUserEventPayload deactivatePayload(User user) {
        return new DeactivateUserEventPayload(ACTOR_ID, user.id(), REASON);
    }

    private User createUser() throws DomainException {
        return User.create(
            UUID.randomUUID(),
            Name.create("Leonardo Silva"),
            Username.create("leonardo"),
            Email.create("leo@email.com"),
            PhoneNumber.create("21999999999"),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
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
            AccountContact.restore(
                Email.create("leo@email.com"),
                PhoneNumber.create("21999999999"),
                false,
                false
            ),
            UserVersion.create(1),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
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
            createdAt,
            updatedAt,
            UUID.randomUUID()
        );

        assertEquals(id, user.id());
        assertEquals(name, user.name());
        assertEquals(username, user.username());
        assertEquals(email, user.contact().email());
        assertEquals(Optional.of(phoneNumber), user.contact().phoneNumber());
        assertFalse(user.contact().isEmailVerified());
        assertFalse(user.contact().isPhoneNumberVerified());
        assertEquals(password, user.password());
        assertEquals(profilePictureId, user.profilePictureId());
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
            createdAt,
            Date.create(UPDATED_AT),
            eventId
        );

        assertEquals(1, user.allDomainEvents().size());

        DomainEvent<?> event = user.allDomainEvents().getFirst();

        CreateUserEvent createEvent = assertInstanceOf(CreateUserEvent.class, event);
        assertEquals(eventId, createEvent.eventId());
        assertEquals(userId, createEvent.aggregateId());
        assertEquals(createdAt, createEvent.occurredAt());
        assertEquals(userId, createEvent.payload().userId());
        assertEquals("leonardox", createEvent.payload().username());
        assertEquals("leo@email.com", createEvent.payload().email());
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
            AccountContact.restore(
                Email.create("leo@email.com"),
                PhoneNumber.create("21999999999"),
                true,
                false
            ),
            UserVersion.create(1),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            Date.create(CREATED_AT),
            Date.create(UPDATED_AT)
        );

        assertEquals(StatusEnum.BANNED, user.status().type());
        assertEquals(Optional.of(changedAt), user.status().changedAt());
        assertEquals(Optional.of(deadlineAt), user.status().deadlineAt());
        assertTrue(user.contact().isEmailVerified());
        assertFalse(user.contact().isPhoneNumberVerified());
    }

    @Test
    void shouldRestoreUserWithoutDomainEvents() throws DomainException {
        User user = restoreUser(UUID.randomUUID());

        assertTrue(user.allDomainEvents().isEmpty());
    }

    @Test
    void shouldChangeEmailAndResetEmailVerification() throws DomainException {
        User original = User.restore(
            UUID.randomUUID(),
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.active(),
            AccountContact.restore(
                Email.create("leo@email.com"),
                PhoneNumber.create("21999999999"),
                true,
                true
            ),
            UserVersion.create(1),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            Date.create(CREATED_AT),
            Date.create(UPDATED_AT)
        );

        Email newEmail = Email.create("new@email.com");
        Date date = Date.create(NEXT_UPDATE);

        User updated =
            original.changeEmail(newEmail, UUID.randomUUID(), changeEmailPayload(original), date);

        assertEquals(newEmail, updated.contact().email());
        assertFalse(updated.contact().isEmailVerified());
        assertTrue(updated.contact().isPhoneNumberVerified());
        assertEquals(date, updated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenChangingEmail() throws DomainException {
        User original = createUser();

        Email originalEmail = original.contact().email();

        User updated = original.changeEmail(
            Email.create("new@email.com"),
            UUID.randomUUID(),
            changeEmailPayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalEmail, original.contact().email());
        assertNotEquals(original.contact().email(), updated.contact().email());
    }

    @Test
    void shouldPreserveOtherValuesWhenChangingEmail() throws DomainException {
        User original = createUser();

        User updated = original.changeEmail(
            Email.create("new@email.com"),
            UUID.randomUUID(),
            changeEmailPayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
        assertEquals(original.name(), updated.name());
        assertEquals(original.username(), updated.username());
        assertEquals(original.status(), updated.status());
        assertEquals(original.contact().phoneNumber(), updated.contact().phoneNumber());
        assertEquals(original.password(), updated.password());
        assertEquals(original.profilePictureId(), updated.profilePictureId());
        assertEquals(
            original.contact().isPhoneNumberVerified(),
            updated.contact().isPhoneNumberVerified()
        );
        assertEquals(original.createdAt(), updated.createdAt());
    }

    @Test
    void shouldCreateChangeEmailDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);
        User original = createUser();
        ChangeEmailEventPayload payload = changeEmailPayload(original);

        User updated = original.changeEmail(Email.create("new@email.com"), eventId, payload, date);

        assertEquals(2, updated.allDomainEvents().size());

        DomainEvent<?> event = updated.allDomainEvents().getLast();

        assertInstanceOf(ChangeEmailEvent.class, event);
        assertEquals(payload, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(updated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    // =========================================================
    // Change Phone Number
    // =========================================================

    @Test
    void shouldChangePhoneNumberAndResetPhoneVerification() throws DomainException {
        User original = User.restore(
            UUID.randomUUID(),
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.active(),
            AccountContact.restore(
                Email.create("leo@email.com"),
                PhoneNumber.create("21999999999"),
                true,
                true
            ),
            UserVersion.create(1),
            HashedPassword.create("$2a$10$hashedpassword"),
            UUID.randomUUID(),
            Date.create(CREATED_AT),
            Date.create(UPDATED_AT)
        );

        PhoneNumber newPhoneNumber = PhoneNumber.create("21979818980");
        Date date = Date.create(NEXT_UPDATE);

        User updated = original.changePhoneNumber(
            newPhoneNumber,
            UUID.randomUUID(),
            changePhonePayload(original),
            date
        );

        assertEquals(Optional.of(newPhoneNumber), updated.contact().phoneNumber());
        assertFalse(updated.contact().isPhoneNumberVerified());
        assertTrue(updated.contact().isEmailVerified());
        assertEquals(date, updated.updatedAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenChangingPhoneNumber() throws DomainException {
        User original = createUser();

        Optional<PhoneNumber> originalPhoneNumber = original.contact().phoneNumber();

        User updated = original.changePhoneNumber(
            PhoneNumber.create("21979818980"),
            UUID.randomUUID(),
            changePhonePayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalPhoneNumber, original.contact().phoneNumber());
        assertNotEquals(original.contact().phoneNumber(), updated.contact().phoneNumber());
    }

    @Test
    void shouldPreserveOtherValuesWhenChangingPhoneNumber() throws DomainException {
        User original = createUser();

        User updated = original.changePhoneNumber(
            PhoneNumber.create("21979818980"),
            UUID.randomUUID(),
            changePhonePayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), updated.id());
        assertEquals(original.name(), updated.name());
        assertEquals(original.username(), updated.username());
        assertEquals(original.status(), updated.status());
        assertEquals(original.contact().email(), updated.contact().email());
        assertEquals(original.password(), updated.password());
        assertEquals(original.profilePictureId(), updated.profilePictureId());
        assertEquals(original.contact().isEmailVerified(), updated.contact().isEmailVerified());
        assertEquals(original.createdAt(), updated.createdAt());
    }

    @Test
    void shouldCreateChangePhoneNumberDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);
        User original = createUser();
        ChangePhoneNumberEventPayload payload = changePhonePayload(original);

        User updated = original.changePhoneNumber(
            PhoneNumber.create("21979818980"),
            eventId,
            payload,
            date
        );

        assertEquals(2, updated.allDomainEvents().size());

        DomainEvent<?> event = updated.allDomainEvents().getLast();

        assertInstanceOf(ChangePhoneNumberEvent.class, event);
        assertEquals(payload, event.payload());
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

        assertEquals(2, updated.allDomainEvents().size());

        DomainEvent<?> event = updated.allDomainEvents().getLast();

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

        User updated = original.changeUsername(
            newUsername,
            UUID.randomUUID(),
            changeUsernamePayload(original),
            date
        );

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
            changeUsernamePayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(originalUsername, original.username());
        assertNotEquals(original.username(), updated.username());
    }

    @Test
    void shouldCreateChangeUsernameDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);
        User original = createUser();
        ChangeUsernameEventPayload payload = changeUsernamePayload(original);

        User updated = original.changeUsername(
            Username.create("newuserx"),
            eventId,
            payload,
            date
        );

        assertEquals(2, updated.allDomainEvents().size());

        DomainEvent<?> event = updated.allDomainEvents().getLast();

        assertInstanceOf(ChangeUsernameEvent.class, event);
        assertEquals(payload, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(updated.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldBanUser() throws DomainException {
        User original = createUser();

        Date date = Date.create(NEXT_UPDATE);
        Date deadline = Date.create(VALID_DEADLINE);

        User banned = original.ban(deadline, UUID.randomUUID(), banPayload(original), date);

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
            banPayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(StatusEnum.ACTIVE, original.status().type());
        assertEquals(StatusEnum.BANNED, banned.status().type());
    }

    @Test
    void shouldCreateBanUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);
        User original = createUser();
        BanUserEventPayload payload = banPayload(original);

        User banned = original.ban(Date.create(VALID_DEADLINE), eventId, payload, date);

        assertEquals(2, banned.allDomainEvents().size());

        DomainEvent<?> event = banned.allDomainEvents().getLast();

        assertInstanceOf(BanUserEvent.class, event);
        assertEquals(payload, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(banned.id(), event.aggregateId());
    }

    @Test
    void shouldSuspendUser() throws DomainException {
        User original = createUser();

        Date date = Date.create(NEXT_UPDATE);
        Date deadline = Date.create(VALID_DEADLINE);

        User suspended =
            original.suspend(deadline, UUID.randomUUID(), suspendPayload(original), date);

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
            suspendPayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(StatusEnum.ACTIVE, original.status().type());
        assertEquals(StatusEnum.SUSPENDED, suspended.status().type());
    }

    @Test
    void shouldCreateSuspendUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);
        User original = createUser();
        SuspendUserEventPayload payload = suspendPayload(original);

        User suspended = original.suspend(Date.create(VALID_DEADLINE), eventId, payload, date);

        assertEquals(2, suspended.allDomainEvents().size());

        DomainEvent<?> event = suspended.allDomainEvents().getLast();

        assertInstanceOf(SuspendUserEvent.class, event);
        assertEquals(payload, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(suspended.id(), event.aggregateId());
        assertEquals(date, event.occurredAt());
    }

    @Test
    void shouldActivateUser() throws DomainException {
        User base = createUser();
        User original = base.suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            suspendPayload(base),
            Date.create(NEXT_UPDATE)
        );
        Date reactivatedAt = Date.create("2026-12-03T00:00:00Z");

        User activated =
            original.activate(UUID.randomUUID(), reactivatePayload(original), reactivatedAt);

        assertEquals(StatusEnum.ACTIVE, activated.status().type());
        assertEquals(Optional.of(reactivatedAt), activated.status().changedAt());
        assertEquals(Optional.empty(), activated.status().deadlineAt());
    }

    @Test
    void shouldNotMutateOriginalUserWhenActivating() throws DomainException {
        User base = createUser();
        User original = base.suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            suspendPayload(base),
            Date.create(NEXT_UPDATE)
        );

        User activated = original.activate(
            UUID.randomUUID(),
            reactivatePayload(original),
            Date.create("2026-12-03T00:00:00Z")
        );

        assertEquals(StatusEnum.SUSPENDED, original.status().type());
        assertEquals(StatusEnum.ACTIVE, activated.status().type());
    }

    @Test
    void shouldCreateActivateUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date reactivatedAt = Date.create("2026-12-03T00:00:00Z");
        User base = createUser();
        User suspended = base.suspend(
            Date.create(VALID_DEADLINE),
            UUID.randomUUID(),
            suspendPayload(base),
            Date.create(NEXT_UPDATE)
        );
        ReactivateUserEventPayload payload = reactivatePayload(suspended);

        User activated = suspended.activate(eventId, payload, reactivatedAt);

        assertEquals(3, activated.allDomainEvents().size());

        DomainEvent<?> event = activated.allDomainEvents().getLast();

        assertInstanceOf(ReactivateUserEvent.class, event);
        assertEquals(payload, event.payload());
        assertEquals(eventId, event.eventId());
        assertEquals(activated.id(), event.aggregateId());
        assertEquals(reactivatedAt, event.occurredAt());
    }

    @Test
    void shouldDeactivateUser() throws DomainException {
        User original = createUser();

        Date date = Date.create(NEXT_UPDATE);
        Date deadline = Date.create(VALID_DEADLINE);

        User deactivated =
            original.deactivate(deadline, UUID.randomUUID(), deactivatePayload(original), date);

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
            deactivatePayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(StatusEnum.ACTIVE, original.status().type());
        assertEquals(StatusEnum.DEACTIVATED, deactivated.status().type());
    }

    @Test
    void shouldCreateDeactivateUserDomainEvent() throws DomainException {
        UUID eventId = UUID.randomUUID();
        Date date = Date.create(NEXT_UPDATE);
        User original = createUser();
        DeactivateUserEventPayload payload = deactivatePayload(original);

        User deactivated =
            original.deactivate(Date.create(VALID_DEADLINE), eventId, payload, date);

        assertEquals(2, deactivated.allDomainEvents().size());

        DomainEvent<?> event = deactivated.allDomainEvents().getLast();

        assertInstanceOf(DeactivateUserEvent.class, event);
        assertEquals(payload, event.payload());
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
            AccountContact.restore(
                Email.create("second@email.com"),
                PhoneNumber.create("21 97981-8980"),
                true,
                true
            ),
            UserVersion.create(1),
            HashedPassword.create("another-hash"),
            null,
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
            AccountContact.restore(
                Email.create("second@email.com"),
                PhoneNumber.create("21 979818980"),
                true,
                true
            ),
            UserVersion.create(1),
            HashedPassword.create("another-hash"),
            null,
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
            changeEmailPayload(original),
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
            changeUsernamePayload(original),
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
            changePhonePayload(original),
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
            banPayload(original),
            Date.create(NEXT_UPDATE)
        );

        assertEquals(original.id(), banned.id());
    }
}
