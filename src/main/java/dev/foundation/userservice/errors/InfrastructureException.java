package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

public class InfrastructureException extends SystemException {
    public InfrastructureException(
        String message,
        String locale,
        ViolationEnum violation,
        int type
    ) {
        super(
            message,
            ExceptionModuleEnum.INFRASTRUCTURE.toString().toLowerCase(),
            locale,
            violation,
            type
        );
    }
}
