package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.ProfilePictureType;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ProfilePictureTypeTest {

    @ParameterizedTest
    @ValueSource(strings = {"png", "PNG", " webp ", "jpeg", "jpg", "gif"})
    void shouldCreateValidProfilePictureType(String input) throws DomainException {
        ProfilePictureType type = ProfilePictureType.create(input);

        assertEquals(input.trim().toLowerCase(), type.value());
    }

    @Test
    void shouldRejectNullImageType() {
        DomainException error = assertThrows(
            DomainException.class,
            () -> ProfilePictureType.create(null)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(ProfilePictureType.class.getSimpleName(), error.locale());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "bmp", "svg"})
    void shouldRejectInvalidOrBlankImageType(String input) {
        DomainException error = assertThrows(
            DomainException.class,
            () -> ProfilePictureType.create(input)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
    }

    @Test
    void shouldCompareByValue() throws DomainException {
        ProfilePictureType a = ProfilePictureType.create("png");
        ProfilePictureType b = ProfilePictureType.create("PNG");
        ProfilePictureType c = ProfilePictureType.create("webp");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}
