package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

public class SystemExceptionTest {

    @Test
    void shouldRejectNullOrigin() {
        assertThrows(
            NullPointerException.class,
            () -> new DomainException("Invalid value", "TestLocale", null)
        );
    }

    @Test
    void shouldRejectBlankOrigin() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new DomainException("Invalid value", "TestLocale", "   ")
        );
    }

    @Test
    void shouldResolveCurrentMethodName() {
        assertTrue(
            OriginResolver.currentMethod()
                .matches("^SystemExceptionTest\\.shouldResolveCurrentMethodName:\\d+$")
        );
    }

    @Test
    void shouldResolveCallerMethodNameThroughHelper() {
        assertTrue(
            helperCallingCallerMethod()
                .matches("^SystemExceptionTest\\.shouldResolveCallerMethodNameThroughHelper:\\d+$")
        );
    }

    @Test
    void shouldNormalizeLambdaMethodName() {
        Supplier<String> supplier = () -> OriginResolver.currentMethod();
        assertTrue(
            supplier.get()
                .matches("^SystemExceptionTest\\.shouldNormalizeLambdaMethodName:\\d+$")
        );
    }

    @Test
    void shouldPreserveOriginAndViolationWhenRelocatingDomainException() {
        DomainException original = new DomainException(
            "Invalid state",
            "User",
            "User.ban:358",
            ViolationEnum.INVALID_STATE
        );

        DomainException relocated = original.at("ChangeStatusUsecase");

        assertEquals("ChangeStatusUsecase", relocated.locale());
        assertEquals("User.ban:358", relocated.origin());
        assertEquals(ViolationEnum.INVALID_STATE, relocated.violation());
    }

    private String helperCallingCallerMethod() {
        return OriginResolver.callerMethod();
    }
}
