package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

public class ApplicationException extends SystemException {
    public ApplicationException(
        String message,
        String locale,
        String origin,
        ViolationEnum violation
    ) {
        super(
            message,
            ExceptionModuleEnum.APPLICATION.toString().toLowerCase(),
            locale,
            origin,
            violation
        );
    }
}
