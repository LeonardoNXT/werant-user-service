package dev.foundation.userservice.errors;

import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

public class PresentationException extends SystemException {
    public PresentationException(
        String message,
        String locale,
        String origin,
        ViolationEnum violation,
        Throwable cause
    ) {
        super(
            message,
            ExceptionModuleEnum.PRESENTATION.toString().toLowerCase(),
            locale,
            origin,
            violation,
            cause
        );
    }
}
