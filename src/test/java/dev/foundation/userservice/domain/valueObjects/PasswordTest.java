package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.Password;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordTest {

    private static Stream<String> provideInvalidPasswords() {
        return Stream.of(
            null,
            "",
            " ",
            "short1A",
            "nouppercase1!",
            "NOLOWERCASE1!",
            "NoDigitsHere!",
            "Valid123-",
            " Valid123!",
            "Valid123! ",
            "Valid\n123!",
            "🗿Password123!"
        );
    }

    @ParameterizedTest(name = "[{index}] Must create a valid password: {0}")
    @ValueSource(strings = {"Password123!", "Valid1234", "123456aB", "SUPERsecret99$", "Ab1*&%$" +
        "#@!?"})
    void shouldCreateValidPassword(String validPassword) throws DomainException {
        Password password = Password.create(validPassword);

        assertNotNull(password);
        assertEquals(validPassword, password.value());
    }

    @ParameterizedTest(name = "[{index}] Must reject invalid passoword: {0}")
    @MethodSource("provideInvalidPasswords")
    void shouldThrowExceptionForInvalidPasswords(String invalidPassword) {
        DomainException error =
            assertThrows(DomainException.class, () -> Password.create(invalidPassword));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(Password.class.getSimpleName(), error.locale);
    }

    @Test
    void shouldConsiderPasswordWithSameValueEquals() throws DomainException {
        Password first = Password.create("StrongPass1!");
        Password second = Password.create("StrongPass1!");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldNotConsiderPasswordWithDifferentValueEquals() throws DomainException {
        Password first = Password.create("StrongPass1!");
        Password second = Password.create("AnotherPass2@");

        assertNotEquals(first, second);
    }
}