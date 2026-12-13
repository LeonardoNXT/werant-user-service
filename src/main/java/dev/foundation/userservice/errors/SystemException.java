package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;

public class SystemException extends Exception {

    private final String module;
    private final String locale;
    private final String origin;
    private final ViolationEnum violation;

    public SystemException(
        String message,
        String module,
        String locale,
        String origin,
        ViolationEnum violation
    ) {
        this(message, module, locale, origin, violation, null);
    }

    public SystemException(
        String message,
        String module,
        String locale,
        String origin,
        ViolationEnum violation,
        Throwable cause
    ) {
        super(message, cause);

        this.module = Objects.requireNonNull(module, "module");
        this.locale = Objects.requireNonNull(locale, "locale");
        this.origin = validateOrigin(origin);
        this.violation = Objects.requireNonNull(violation, "violation");
    }

    private static String validateOrigin(String origin) {
        Objects.requireNonNull(origin, "origin");
        if (origin.isBlank()) {
            throw new IllegalArgumentException("origin must not be blank");
        }
        return origin;
    }

    public String module() {
        return this.module;
    }

    public String locale() {
        return this.locale;
    }

    public String origin() {
        return this.origin;
    }

    public ViolationEnum violation() {
        return this.violation;
    }
}