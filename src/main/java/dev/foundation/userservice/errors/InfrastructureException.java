package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;

public class InfrastructureException extends SystemException {

    public InfrastructureException(
        String message,
        String locale,
        ViolationEnum violation
    ) {
        super(
            message,
            ExceptionModuleEnum.INFRASTRUCTURE.toString().toLowerCase(),
            locale,
            violation,
            null
        );
    }

    public InfrastructureException(
        String message,
        String locale,
        ViolationEnum violation,
        Throwable cause
    ) {
        super(
            message,
            ExceptionModuleEnum.INFRASTRUCTURE.toString().toLowerCase(),
            locale,
            violation,
            Objects.requireNonNull(cause)
        );
    }
}
