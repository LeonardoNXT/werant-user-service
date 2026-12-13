package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ViolationEnum;

public class SystemException extends Exception {
    public String module;
    public String locale;
    public ViolationEnum violation;

    public SystemException(
        String message,
        String module,
        String locale,
        ViolationEnum violation
    ) {
        this(message, module, locale, violation, null);
    }

    public SystemException(
        String message,
        String module,
        String locale,
        ViolationEnum violation,
        Throwable cause
    ) {
        super(message, cause);
        this.module = module;
        this.locale = locale;
        this.violation = violation;
    }
}
