package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.domain.pattern.PhoneNumberPattern;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;

public final class PhoneNumber {
    private final String phoneNumber;

    private PhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public static PhoneNumber create(String phoneNumber) throws DomainException {

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw exception("Phone number cannot be null or empty.");
        }

        String trimmedPhoneNumber = phoneNumber.trim();

        if (!PhoneNumberPattern.PATTERN.matcher(trimmedPhoneNumber).matches()) {
            throw exception("The input must match the required format.");
        }

        return new PhoneNumber(trimmedPhoneNumber);
    }

    private static DomainException exception(String message) {
        return new DomainException(
            message,
            PhoneNumber.class.getSimpleName(),
            OriginResolver.callerMethod()
        );
    }

    public String value() {
        return this.phoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PhoneNumber PN))
            return false;
        return this.value().equals(PN.phoneNumber);
    }

    @Override
    public int hashCode() {
        return this.value().hashCode();
    }
}
