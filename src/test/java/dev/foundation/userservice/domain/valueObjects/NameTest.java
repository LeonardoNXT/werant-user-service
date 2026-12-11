package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.value_objects.Name;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class NameTest {
    @Test
    void shouldConsiderNameWithSameValueEquals() throws DomainException {
        Name first = Name.create("Leonardo Leal");
        Name second = Name.create("Leonardo Leal");

        assertEquals(first, second);
    }

    @Test
    void shouldConsiderNameWithDifferentValueEquals() throws DomainException {
        Name first = Name.create("Leonardo Leal");
        Name second = Name.create("Giovanni Alencar");

        assertNotEquals(first, second);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Leo\u0000nardo", "Leonardo\nLeal", "Leonardo123", "Leonardo_Leal",
        "Leonardo@Leal", "L", "a", "Le",
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "L.", "-Leonardo", "Leonardo-", "Leonardo  Leal"})
    void shouldConsiderInvalidUsernames(String name) {
        DomainException error = assertThrows(DomainException.class, () -> Name.create(name));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(Name.class.getSimpleName(), error.locale);
    }
}
