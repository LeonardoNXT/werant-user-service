package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.ProfilePictureStatus;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ProfilePictureStatusTest {

    @ParameterizedTest
    @ValueSource(strings = {"active", "ACTIVE", " deactivated ", "suspended", "banned"})
    void shouldCreateValidProfilePictureStatus(String input) throws DomainException {
        ProfilePictureStatus status = ProfilePictureStatus.create(input);

        assertEquals(input.trim().toLowerCase(), status.value());
    }

    @Test
    void shouldRejectNullStatus() {
        DomainException error = assertThrows(
            DomainException.class,
            () -> ProfilePictureStatus.create(null)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(ProfilePictureStatus.class.getSimpleName(), error.locale());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "deleted", "pending"})
    void shouldRejectInvalidOrBlankStatus(String input) {
        DomainException error = assertThrows(
            DomainException.class,
            () -> ProfilePictureStatus.create(input)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
    }

    @Test
    void shouldCompareByValue() throws DomainException {
        ProfilePictureStatus a = ProfilePictureStatus.create("active");
        ProfilePictureStatus b = ProfilePictureStatus.create("ACTIVE");
        ProfilePictureStatus c = ProfilePictureStatus.create("banned");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}
