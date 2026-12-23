package dev.foundation.userservice.domain.enums;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum UserStatusEnum {
    ACTIVE, SUSPENDED, BANNED, DEACTIVATED;

    public static Optional<UserStatusEnum> fromValue(String value) {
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

