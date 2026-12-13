package dev.foundation.userservice.domain.rules;

import java.time.Duration;

public class DefaultDurationTimeRule {
    public static final Duration MIN_USER_BANISHMENT_DURATION = Duration.ofDays(30);
    public static final Duration MAX_USER_BANISHMENT_DURATION = Duration.ofDays(90);

    public static final Duration MIN_USER_DEACTIVATION_DURATION = Duration.ofDays(30);
    public static final Duration MAX_USER_DEACTIVATION_DURATION = Duration.ofDays(90);

    public static final Duration MIN_USER_SUSPENSION_DURATION = Duration.ofDays(1);
    public static final Duration MAX_USER_SUSPENSION_DURATION = Duration.ofDays(365 * 5);
}
