package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.domain.enums.UserStatusEnum;
import dev.foundation.userservice.domain.rules.DefaultDurationTimeRule;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.function.ToLongFunction;

public final class AccountStatus {
    private final UserStatusEnum type;
    private final Date changedAt;
    private final Date deadlineAt;

    private AccountStatus(
        UserStatusEnum type,
        Date changedAt,
        Date deadlineAt
    ) throws DomainException {
        validateInvariants(type, changedAt, deadlineAt);
        this.type = type;
        this.changedAt = changedAt;
        this.deadlineAt = deadlineAt;
    }

    public static AccountStatus active() throws DomainException {
        return new AccountStatus(UserStatusEnum.ACTIVE, null, null);
    }

    public static AccountStatus active(Date now) throws DomainException {
        if (now == null) {
            throw exception("statusChangedAt is required.", ViolationEnum.MISSING_REQUIRED_FIELD);
        }

        return new AccountStatus(UserStatusEnum.ACTIVE, now, null);
    }

    public static AccountStatus banned(Date now, Date deadline) throws DomainException {
        validateTransitionDates(
            now,
            deadline,
            DefaultDurationTimeRule.MIN_USER_BANISHMENT_DURATION,
            DefaultDurationTimeRule.MAX_USER_BANISHMENT_DURATION,
            TimeUnit.DAY
        );

        return new AccountStatus(UserStatusEnum.BANNED, now, deadline);
    }

    public static AccountStatus suspended(Date now, Date deadline) throws DomainException {
        validateTransitionDates(
            now,
            deadline,
            DefaultDurationTimeRule.MIN_USER_SUSPENSION_DURATION,
            DefaultDurationTimeRule.MAX_USER_SUSPENSION_DURATION,
            TimeUnit.DAY
        );

        return new AccountStatus(UserStatusEnum.SUSPENDED, now, deadline);
    }

    public static AccountStatus deactivated(Date now, Date deadline) throws DomainException {
        validateTransitionDates(
            now,
            deadline,
            DefaultDurationTimeRule.MIN_USER_DEACTIVATION_DURATION,
            DefaultDurationTimeRule.MAX_USER_DEACTIVATION_DURATION,
            TimeUnit.DAY
        );

        return new AccountStatus(UserStatusEnum.DEACTIVATED, now, deadline);
    }

    public static AccountStatus restore(
        UserStatusEnum type,
        Date changedAt,
        Date deadlineAt
    ) throws DomainException {
        return new AccountStatus(type, changedAt, deadlineAt);
    }

    public static AccountStatus restore(
        String type,
        Date changedAt,
        Date deadlineAt
    ) throws DomainException {
        return new AccountStatus(parseType(type), changedAt, deadlineAt);
    }

    private static UserStatusEnum parseType(String type) throws DomainException {
        if (type == null || type.isBlank()) {
            throw exception("Account status cannot be empty.", ViolationEnum.INVALID_ARGUMENT);
        }

        Optional<UserStatusEnum> parsed = UserStatusEnum.fromValue(type);
        if (parsed.isEmpty()) {
            throw exception(
                "Invalid status provided. Must be active, deactivated, banned, or suspended.",
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        return parsed.get();
    }

    private static void validateInvariants(
        UserStatusEnum type,
        Date changedAt,
        Date deadlineAt
    ) throws DomainException {
        if (type == null) {
            throw exception(
                "Account status type cannot be null.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        boolean requiresTemporalWindow = switch (type) {
            case ACTIVE -> false;
            case BANNED, SUSPENDED, DEACTIVATED -> true;
        };

        if (!requiresTemporalWindow) {
            if (deadlineAt != null) {
                throw exception(
                    "The field statusDeadlineAt must be null when account is active.",
                    ViolationEnum.INVARIANT_VIOLATION
                );
            }
            return;
        }

        if (changedAt == null) {
            throw exception(
                String.format(
                    "The field statusChangedAt is required when the account is %s.",
                    type.value()
                ),
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (deadlineAt == null) {
            throw exception(
                String.format(
                    "The field statusDeadlineAt is required when the account is %s.",
                    type.value()
                ),
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (!deadlineAt.value().isAfter(changedAt.value())) {
            throw exception(
                "The statusDeadlineAt must be after statusChangedAt.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }
    }

    private static void validateTransitionDates(
        Date now,
        Date deadline,
        Duration min,
        Duration max,
        TimeUnit unit
    ) throws DomainException {
        DefaultDurationTimeRule.validateRange("AccountStatusTransition", min, max);

        if (now == null) {
            throw exception("statusChangedAt is required.", ViolationEnum.MISSING_REQUIRED_FIELD);
        }

        if (deadline == null) {
            throw exception("statusDeadlineAt is required.", ViolationEnum.MISSING_REQUIRED_FIELD);
        }

        if (deadline.value().isBefore(now.value().plus(min))) {
            throw exception(
                String.format(
                    "The statusDeadlineAt must be at least %s from now.",
                    unit.format(min)
                ),
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        if (deadline.value().isAfter(now.value().plus(max))) {
            throw exception(
                String.format(
                    "The statusDeadlineAt must be at most %s from now.",
                    unit.format(max)
                ),
                ViolationEnum.INVALID_ARGUMENT
            );
        }
    }

    private static DomainException exception(String message, ViolationEnum violation) {
        return new DomainException(
            message,
            AccountStatus.class.getSimpleName(),
            OriginResolver.callerMethod(),
            violation
        );
    }

    public UserStatusEnum type() {
        return this.type;
    }

    public Optional<Date> changedAt() {
        return Optional.ofNullable(this.changedAt);
    }

    public Optional<Date> deadlineAt() {
        return Optional.ofNullable(this.deadlineAt);
    }

    public boolean isActive() {
        return this.type == UserStatusEnum.ACTIVE;
    }

    public boolean isBanned() {
        return this.type == UserStatusEnum.BANNED;
    }

    public boolean isSuspended() {
        return this.type == UserStatusEnum.SUSPENDED;
    }

    public boolean isDeactivated() {
        return this.type == UserStatusEnum.DEACTIVATED;
    }

    /**
     * Returns {@code true} when this status has a deadline and {@code now} is at or after
     * that deadline instant (half-open window {@code [changedAt, deadlineAt)}).
     */
    public boolean isDeadlineExpired(Date now) {
        Objects.requireNonNull(now, "now");
        return this.deadlineAt != null && !now.value().isBefore(this.deadlineAt.value());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof AccountStatus other))
            return false;
        return this.type == other.type && Objects.equals(this.changedAt, other.changedAt) &&
            Objects.equals(this.deadlineAt, other.deadlineAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.type, this.changedAt, this.deadlineAt);
    }

    private enum TimeUnit {
        DAY(Duration::toDays, "day"), HOUR(Duration::toHours, "hour"), MINUTE(
            Duration::toMinutes,
            "minute"
        );

        private final ToLongFunction<Duration> converter;
        private final String unit;

        TimeUnit(ToLongFunction<Duration> converter, String unit) {
            this.converter = converter;
            this.unit = unit;
        }

        private long convert(Duration duration) {
            return this.converter.applyAsLong(duration);
        }

        public String format(Duration duration) {
            long value = convert(duration);
            return "%d %s%s".formatted(value, unit, value == 1 ? "" : "s");
        }
    }
}
