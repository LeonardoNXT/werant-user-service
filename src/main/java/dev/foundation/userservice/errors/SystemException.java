package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ViolationEnum;

public class SystemException extends Exception {
    public String module;
    public String locale;
    public ViolationEnum violation;
    public int code;

    public SystemException(
        String message,
        String module,
        String locale,
        ViolationEnum violation,
        int code
    ) {
        super(message);
        this.module = module;
        this.locale = locale;
        this.violation = violation;
        this.code = code;
    }
}
