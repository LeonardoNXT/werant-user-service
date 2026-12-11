package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.Username;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class UsernameTest {
    @Test
    void shouldConsiderUsernameWithSameValueEquals() throws DomainException {
        Username first = Username.create("NXT Y YTNIF");
        Username second = Username.create("NXT Y YTNIF");

        assertEquals(first, second);
    }

    @Test
    void shouldConsiderUsernameWithDifferentValueEquals() throws DomainException {
        Username first = Username.create("NXT Y YTNIF");
        Username second = Username.create("nxt y ytnif");

        assertNotEquals(first, second);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Leo\u0000nardo", "Leonardo\nLeal", "Leonardo123", "Leonardo_Leal",
        "Leonardo@Leal", "L", "a", "Le",
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "L.", "-Leonardo", "Leonardo-", "Leonardo  Leal"})
    void shouldConsiderInvalidUsernames(String username) {
        DomainException error =
            assertThrows(DomainException.class, () -> Username.create(username));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(Username.class.getSimpleName(), error.locale);
    }
}
