package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.domain.pattern.WRNPattern;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

public class WRN {
    private final String value;

    private WRN(String value) {
        this.value = value;
    }

    public static WRN create(String werantResourceName) throws DomainException {
        if (werantResourceName == null || werantResourceName.isEmpty()) {
            throw exception("WRN cannot be null", ViolationEnum.INVALID_ARGUMENT);
        }

        if (werantResourceName.isBlank()) {
            throw exception(
                "WRN cannot be empty or has only space",
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        String trimmedWRN = werantResourceName.trim();

        if (!WRNPattern.PATTERN.matcher(trimmedWRN).matches()) {
            throw exception("WRN has invalid format", ViolationEnum.INVALID_ARGUMENT);
        }

        return new WRN(werantResourceName);
    }

    private static DomainException exception(String message, ViolationEnum violationEnum) {
        return new DomainException(
            message,
            WRN.class.getSimpleName(),
            OriginResolver.callerMethod(),
            violationEnum
        );
    }

    public String value() {
        return this.value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof WRN usernameVo))
            return false;
        return this.value.equals(usernameVo.value());
    }

    @Override
    public int hashCode() {
        return this.value.hashCode();
    }
}
