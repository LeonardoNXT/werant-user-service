package dev.foundation.userservice.errors;


import dev.foundation.userservice.errors.types.ExceptionModuleEnum;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Optional;

public class PresentationException extends SystemException {
    public PresentationException(
        String message,
        String locale,
        ViolationEnum violation,
        int type,
        Throwable cause
    ) {
        super(
            message,
            ExceptionModuleEnum.PRESENTATION.toString().toLowerCase(),
            locale,
            violation,
            type,
            Optional.of(cause)
        );
    }
}
