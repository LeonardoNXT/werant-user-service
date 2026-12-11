package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.Email;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;


public class EmailTest {
    @Test
    void shouldConsiderEmailsWithSameValueEquals() throws DomainException {
        Email first = Email.create("example@gmail.com");
        Email second = Email.create("example@gmail.com");
        assertEquals(first, second);
    }

    @Test
    void shouldNotConsiderEmailsWithDifferentValueEquals() throws DomainException {
        Email first = Email.create("example.test@gmail.com");
        Email second = Email.create("example@gmail.com");

        assertNotEquals(first, second);
    }

    @Test
    void shouldConsiderReturnWithSameValue() throws DomainException {
        Email email = Email.create("example.test@gmail.com");
        assertEquals("example.test@gmail.com", email.value());
    }

    @Test
    void shouldNotConsiderReturnWithDifferentValue() throws DomainException {
        Email email = Email.create("example.test@gmail.com");
        assertNotEquals("example@gmail.com", email);
    }

    @ParameterizedTest
    @ValueSource(strings = {"leo\u0000nardo@gmail.com", "leonardo@gma\\il.com", "leo nardo@gmail" +
        ".com", "leonardo@gmail..com", "leonardo.@gmail.com", ".leonardo@gmail.com", "leonardo" +
        "@://-domain.com", "leonardo@gmail.c", "\"leonardo@gmail.com", "leonardo(comentario)" +
        "@gmail.com", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
        "@gmail.com", "leonardo" +
        "@aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.com"})
    void shouldNotConsiderInvalidEmailFirst(String email) throws DomainException {
        DomainException error = assertThrows(DomainException.class, () -> Email.create(email));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(Email.class.getSimpleName(), error.locale);
    }

}
