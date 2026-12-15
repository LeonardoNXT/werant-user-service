package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;
import java.util.Optional;

public final class AccountContact {
    private final Email email;
    private final PhoneNumber phoneNumber;
    private final boolean emailVerified;
    private final boolean phoneNumberVerified;

    private AccountContact(
        Email email,
        PhoneNumber phoneNumber,
        boolean emailVerified,
        boolean phoneNumberVerified
    ) throws DomainException {

        validateInvariants(email, phoneNumber, phoneNumberVerified);

        // required field
        this.email = email;
        this.emailVerified = emailVerified;
        this.phoneNumberVerified = phoneNumberVerified;

        // non required field
        this.phoneNumber = phoneNumber;

    }

    private static void validateInvariants(
        Email email,
        PhoneNumber phoneNumber,
        boolean phoneNumberVerified
    ) throws DomainException {
        if (email == null) {
            throw exception(
                "The email field is required and cannot be null.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (phoneNumber == null && phoneNumberVerified) {
            throw exception(
                "Phone number is null and cannot be verified.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }
    }

    private static DomainException exception(String message, ViolationEnum violation) {
        return new DomainException(
            message,
            AccountContact.class.getSimpleName(),
            OriginResolver.callerMethod(),
            violation
        );
    }

    public static AccountContact create(
        Email email,
        PhoneNumber phoneNumber
    ) throws DomainException {
        return new AccountContact(email, phoneNumber, false, false);
    }

    public static AccountContact restore(
        Email email,
        PhoneNumber phoneNumber,
        boolean emailVerified,
        boolean phoneNumberVerified
    ) throws DomainException {
        return new AccountContact(email, phoneNumber, emailVerified, phoneNumberVerified);
    }

    public AccountContact changeEmail(Email newEmail) throws DomainException {

        if (newEmail == null) {
            throw exception("The field email cannot be null.", ViolationEnum.INVALID_ARGUMENT);
        }

        if (this.email.equals(newEmail)) {
            throw exception(
                "The field email cannot be the same as the current one",
                ViolationEnum.INVALID_STATE
            );
        }

        return new AccountContact(newEmail, this.phoneNumber, false, this.phoneNumberVerified);
    }

    public AccountContact verifyEmail(Email email) throws DomainException {
        if (!this.email.equals(email)) {
            throw exception(
                "The provided email does not match the account email.",
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        if (this.emailVerified) {
            throw exception("The email is already verified.", ViolationEnum.INVALID_STATE);
        }

        return new AccountContact(this.email, this.phoneNumber, true, this.phoneNumberVerified);
    }

    public AccountContact changePhoneNumber(PhoneNumber newPhoneNumber) throws DomainException {

        if (newPhoneNumber == null) {
            throw exception(
                "The field phoneNumber is required and cannot be null",
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        if (Objects.equals(this.phoneNumber, newPhoneNumber)) {
            throw exception(
                "The new phone number must differ from the current one.",
                ViolationEnum.INVALID_STATE
            );
        }

        return new AccountContact(this.email, newPhoneNumber, emailVerified, false);

    }

    public AccountContact verifyPhoneNumber(PhoneNumber input) throws DomainException {
        if (this.phoneNumber == null) {
            throw exception(
                "The account has no phone number to verify.",
                ViolationEnum.INVALID_STATE
            );
        }

        if (!this.phoneNumber.equals(input)) {
            throw exception(
                "The provided phone number does not match the account phone number.",
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        if (this.phoneNumberVerified) {
            throw exception("The phoneNumber is already verified.", ViolationEnum.INVALID_STATE);
        }

        return new AccountContact(this.email, this.phoneNumber, this.emailVerified, true);
    }

    public Email email() {
        return this.email;
    }

    public Optional<PhoneNumber> phoneNumber() {
        return Optional.ofNullable(this.phoneNumber);
    }

    public boolean isEmailVerified() {
        return this.emailVerified;
    }

    public boolean isPhoneNumberVerified() {
        return this.phoneNumberVerified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof AccountContact other))
            return false;
        return Objects.equals(this.email, other.email) &&
            Objects.equals(this.phoneNumber, other.phoneNumber) &&
            this.emailVerified == other.emailVerified &&
            this.phoneNumberVerified == other.phoneNumberVerified;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            this.email,
            this.phoneNumber,
            this.emailVerified,
            this.phoneNumberVerified
        );
    }
}
