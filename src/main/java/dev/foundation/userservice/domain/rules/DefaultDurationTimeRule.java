package dev.foundation.userservice.domain.rules;

import java.time.Duration;
import java.util.Objects;

public final class DefaultDurationTimeRule {
    public static final Duration MIN_USER_BANISHMENT_DURATION = Duration.ofDays(30);
    public static final Duration MAX_USER_BANISHMENT_DURATION = Duration.ofDays(90);

    public static final Duration MIN_USER_DEACTIVATION_DURATION = Duration.ofDays(30);
    public static final Duration MAX_USER_DEACTIVATION_DURATION = Duration.ofDays(90);

    public static final Duration MIN_USER_SUSPENSION_DURATION = Duration.ofDays(1);
    public static final Duration MAX_USER_SUSPENSION_DURATION = Duration.ofDays(365 * 5);

    static {
        validateRange("USER_BANISHMENT_DURATION", MIN_USER_BANISHMENT_DURATION, MAX_USER_BANISHMENT_DURATION);
        validateRange("USER_DEACTIVATION_DURATION", MIN_USER_DEACTIVATION_DURATION, MAX_USER_DEACTIVATION_DURATION);
        validateRange("USER_SUSPENSION_DURATION", MIN_USER_SUSPENSION_DURATION, MAX_USER_SUSPENSION_DURATION);
    }

    private DefaultDurationTimeRule() {
    }

    public static void validateRange(String ruleName, Duration min, Duration max) {
        Objects.requireNonNull(min, ruleName + " min duration must not be null");
        Objects.requireNonNull(max, ruleName + " max duration must not be null");

        if (!min.isPositive() || !max.isPositive()) {
            throw new IllegalStateException(ruleName + " durations must be strictly positive.");
        }

        if (min.compareTo(max) > 0) {
            throw new IllegalStateException(ruleName + " min duration must be <= max duration.");
        }
    }
}
