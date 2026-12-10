package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Optional;

public class SystemException extends Exception {
    public String module;
    public String locale;
    public ViolationEnum violation;
    public int code;
    public Optional<Throwable> cause;

    public SystemException(
        String message,
        String module,
        String locale,
        ViolationEnum violation,
        int code,
        Optional<Throwable> cause
    ) {
        super(message);
        this.module = module;
        this.locale = locale;
        this.violation = violation;
        this.code = code;
        this.cause = cause;
    }
}
