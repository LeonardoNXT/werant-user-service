package dev.foundation.userservice.domain.enums;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum PermissionStatusEnum {
    ACTIVE, DEPRECATED, RETIRED;

    public static Optional<PermissionStatusEnum> fromValue(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT);

        return Arrays
            .stream(values())
            .filter(status -> status.name().equals(normalized))
            .findFirst();
    }

    public String value() {
        return this.name().toLowerCase(Locale.ROOT);
    }


}
