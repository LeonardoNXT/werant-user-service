package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Objects;

public class InfrastructureException extends SystemException {

    public InfrastructureException(
        String message,
        String locale,
        String origin,
        ViolationEnum violation
    ) {
        super(
            message,
            ExceptionModuleEnum.INFRASTRUCTURE.toString().toLowerCase(),
            locale,
            origin,
            violation,
            null
        );
    }

    public InfrastructureException(
        String message,
        String locale,
        String origin,
        ViolationEnum violation,
        Throwable cause
    ) {
        super(
            message,
            ExceptionModuleEnum.INFRASTRUCTURE.toString().toLowerCase(),
            locale,
            origin,
            violation,
            Objects.requireNonNull(cause)
        );
    }
}
