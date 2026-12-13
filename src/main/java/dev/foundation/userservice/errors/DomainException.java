package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Locale;

public class DomainException extends SystemException {

    public DomainException(String message, String locale, ViolationEnum violation) {
        super(
            message,
            ExceptionModuleEnum.DOMAIN.toString().toLowerCase(Locale.ROOT),
            locale,
            violation
        );
    }

    public DomainException(String message, String locale) {
        super(
            message,
            ExceptionModuleEnum.DOMAIN.toString().toLowerCase(),
            locale,
            ViolationEnum.INVALID_ARGUMENT
        );
    }

    public DomainException at(String locale) {
        return new DomainException(this.getMessage(), locale);
    }
}
