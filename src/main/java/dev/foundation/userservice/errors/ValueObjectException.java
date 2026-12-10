package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Optional;

public class ValueObjectException extends SystemException {
    public ValueObjectException(String message, String locale) {
        super(
            message,
            ExceptionModuleEnum.VALUE_OBJECT.toString().toLowerCase(),
            locale,
            ViolationEnum.INVALID_ARGUMENT,
            ExceptionType.INVALID_ARGUMENT,
            Optional.empty()
        );
    }

    public ValueObjectException at(String locale) {
        return new ValueObjectException(this.getMessage(), locale);
    }
}
