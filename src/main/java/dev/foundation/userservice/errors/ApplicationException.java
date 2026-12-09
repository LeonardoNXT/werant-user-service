package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

public class ApplicationException extends SystemException {
    public ApplicationException(String message, String locale, ViolationEnum violation, int type) {
        super(
            message,
            ExceptionModuleEnum.APPLICATION.toString().toLowerCase(),
            locale,
            violation,
            type
        );
    }
}
