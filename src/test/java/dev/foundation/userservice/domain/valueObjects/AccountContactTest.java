package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.AccountContact;
import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.domain.value_objects.PhoneNumber;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class AccountContactTest {

    @Test
    void shouldCreateUnverifiedContact() throws DomainException {
        Email email = Email.create("leo@email.com");
        PhoneNumber phone = PhoneNumber.create("21999999999");

        AccountContact contact = AccountContact.create(email, phone);

        assertEquals(email, contact.email());
        assertEquals(Optional.of(phone), contact.phoneNumber());
        assertFalse(contact.isEmailVerified());
        assertFalse(contact.isPhoneNumberVerified());
    }

    @Test
    void shouldCreateUnverifiedContactWithoutPhoneNumber() throws DomainException {
        Email email = Email.create("leo@email.com");

        AccountContact contact = AccountContact.create(email, null);

        assertEquals(email, contact.email());
        assertEquals(Optional.empty(), contact.phoneNumber());
        assertFalse(contact.isEmailVerified());
        assertFalse(contact.isPhoneNumberVerified());
    }

    @Test
    void shouldRejectNullEmailOnCreate() {
        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountContact.create(null, null)
        );

        assertEquals(ViolationEnum.INVARIANT_VIOLATION, error.violation());
        assertEquals(AccountContact.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^AccountContact\\.validateInvariants:\\d+$"));
    }

    @Test
    void shouldRejectVerifiedPhoneWhenPhoneIsNullOnRestore() throws DomainException {
        Email email = Email.create("leo@email.com");

        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountContact.restore(email, null, false, true)
        );

        assertEquals(ViolationEnum.INVARIANT_VIOLATION, error.violation());
        assertTrue(error.origin().matches("^AccountContact\\.validateInvariants:\\d+$"));
    }

    @Test
    void shouldChangeEmailAndResetEmailVerification() throws DomainException {
        Email oldEmail = Email.create("leo@email.com");
        Email newEmail = Email.create("new@email.com");
        PhoneNumber phone = PhoneNumber.create("21999999999");

        AccountContact verified = AccountContact.restore(oldEmail, phone, true, true);
        AccountContact updated = verified.changeEmail(newEmail);

        assertEquals(newEmail, updated.email());
        assertFalse(updated.isEmailVerified());
        assertTrue(updated.isPhoneNumberVerified());
        assertEquals(Optional.of(phone), updated.phoneNumber());
    }

    @Test
    void shouldRejectNullOrSameEmailOnChange() throws DomainException {
        Email email = Email.create("leo@email.com");
        AccountContact contact = AccountContact.create(email, null);

        DomainException nullError = assertThrows(
            DomainException.class,
            () -> contact.changeEmail(null)
        );
        assertEquals(ViolationEnum.INVALID_ARGUMENT, nullError.violation());

        DomainException sameError = assertThrows(
            DomainException.class,
            () -> contact.changeEmail(Email.create("leo@email.com"))
        );
        assertEquals(ViolationEnum.INVALID_STATE, sameError.violation());
    }

    @Test
    void shouldVerifyMatchingEmail() throws DomainException {
        Email email = Email.create("leo@email.com");
        AccountContact contact = AccountContact.create(email, null);

        AccountContact verified = contact.verifyEmail(email);

        assertTrue(verified.isEmailVerified());
        assertFalse(contact.isEmailVerified());
    }

    @Test
    void shouldRejectMismatchedOrAlreadyVerifiedEmail() throws DomainException {
        Email email = Email.create("leo@email.com");
        Email other = Email.create("other@email.com");
        AccountContact contact = AccountContact.create(email, null);

        DomainException mismatch = assertThrows(
            DomainException.class,
            () -> contact.verifyEmail(other)
        );
        assertEquals(ViolationEnum.INVALID_ARGUMENT, mismatch.violation());

        AccountContact verified = contact.verifyEmail(email);
        DomainException alreadyVerified = assertThrows(
            DomainException.class,
            () -> verified.verifyEmail(email)
        );
        assertEquals(ViolationEnum.INVALID_STATE, alreadyVerified.violation());
    }

    @Test
    void shouldChangePhoneNumberAndResetPhoneVerification() throws DomainException {
        Email email = Email.create("leo@email.com");
        PhoneNumber oldPhone = PhoneNumber.create("21999999999");
        PhoneNumber newPhone = PhoneNumber.create("21979818980");

        AccountContact verified = AccountContact.restore(email, oldPhone, true, true);
        AccountContact updated = verified.changePhoneNumber(newPhone);

        assertEquals(Optional.of(newPhone), updated.phoneNumber());
        assertFalse(updated.isPhoneNumberVerified());
        assertTrue(updated.isEmailVerified());
    }

    @Test
    void shouldRejectNullOrSamePhoneNumberOnChange() throws DomainException {
        Email email = Email.create("leo@email.com");
        PhoneNumber phone = PhoneNumber.create("21999999999");
        AccountContact contact = AccountContact.create(email, phone);

        DomainException nullError = assertThrows(
            DomainException.class,
            () -> contact.changePhoneNumber(null)
        );
        assertEquals(ViolationEnum.INVALID_ARGUMENT, nullError.violation());

        DomainException sameError = assertThrows(
            DomainException.class,
            () -> contact.changePhoneNumber(PhoneNumber.create("21999999999"))
        );
        assertEquals(ViolationEnum.INVALID_STATE, sameError.violation());
    }

    @Test
    void shouldVerifyMatchingPhoneNumber() throws DomainException {
        Email email = Email.create("leo@email.com");
        PhoneNumber phone = PhoneNumber.create("21999999999");
        AccountContact contact = AccountContact.create(email, phone);

        AccountContact verified = contact.verifyPhoneNumber(phone);

        assertTrue(verified.isPhoneNumberVerified());
        assertFalse(contact.isPhoneNumberVerified());
    }

    @Test
    void shouldRejectPhoneVerificationWhenMissingMismatchedOrAlreadyVerified() throws DomainException {
        Email email = Email.create("leo@email.com");
        PhoneNumber phone = PhoneNumber.create("21999999999");
        PhoneNumber other = PhoneNumber.create("21979818980");

        AccountContact withoutPhone = AccountContact.create(email, null);
        DomainException missing = assertThrows(
            DomainException.class,
            () -> withoutPhone.verifyPhoneNumber(phone)
        );
        assertEquals(ViolationEnum.INVALID_STATE, missing.violation());

        AccountContact withPhone = AccountContact.create(email, phone);
        DomainException mismatch = assertThrows(
            DomainException.class,
            () -> withPhone.verifyPhoneNumber(other)
        );
        assertEquals(ViolationEnum.INVALID_ARGUMENT, mismatch.violation());

        AccountContact verified = withPhone.verifyPhoneNumber(phone);
        DomainException alreadyVerified = assertThrows(
            DomainException.class,
            () -> verified.verifyPhoneNumber(phone)
        );
        assertEquals(ViolationEnum.INVALID_STATE, alreadyVerified.violation());
    }

    @Test
    void shouldConsiderContactsWithSameValuesEquals() throws DomainException {
        Email email = Email.create("leo@email.com");
        PhoneNumber phone = PhoneNumber.create("21999999999");

        AccountContact first = AccountContact.restore(email, phone, true, false);
        AccountContact second = AccountContact.restore(email, phone, true, false);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
