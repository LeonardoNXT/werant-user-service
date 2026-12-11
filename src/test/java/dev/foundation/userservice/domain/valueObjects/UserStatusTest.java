package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.UserStatus;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class UserStatusTest {

    private static Stream<String> provideInvalidStatuses() {
        return Stream.of(
            null,
            "",
            " ",
            "   \n \t  ",
            "deleted",
            "admin",
            "123",
            "🗿",
            "act ive",
            "active_"
        );
    }

    @ParameterizedTest(name = "[{index}] Must create a valid status: {0}")
    @ValueSource(strings = {"active", "deactivated", "banned", "suspended", "ACTIVE", "  Active  "
        , "sUsPeNdEd", " BANNED\n"})
    void shouldCreateValidUserStatus(String validStatus) throws DomainException {
        UserStatus status = UserStatus.create(validStatus);

        assertNotNull(status);
        assertEquals(validStatus.trim().toLowerCase(), status.value());
    }

    @ParameterizedTest(name = "[{index}] Must reject a invalid status {0}")
    @MethodSource("provideInvalidStatuses")
    void shouldThrowExceptionForInvalidStatuses(String invalidStatus) {
        DomainException error =
            assertThrows(DomainException.class, () -> UserStatus.create(invalidStatus));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(UserStatus.class.getSimpleName(), error.locale);
    }

    @Test
    void shouldConsiderStatusWithSameValueEquals() throws DomainException {
        UserStatus first = UserStatus.create("active");
        UserStatus second =
            UserStatus.create(" ACTIVE "); // Entrada bagunçada, mas resultado deve ser igual

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // --- Provider de Dados Caóticos ---

    @Test
    void shouldNotConsiderStatusWithDifferentValueEquals() throws DomainException {
        UserStatus first = UserStatus.create("active");
        UserStatus second = UserStatus.create("suspended");

        assertNotEquals(first, second);
    }
}