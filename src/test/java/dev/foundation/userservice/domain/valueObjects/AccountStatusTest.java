package dev.foundation.userservice.domain.valueObjects;

import dev.foundation.userservice.domain.enums.UserStatusEnum;
import dev.foundation.userservice.domain.rules.DefaultDurationTimeRule;
import dev.foundation.userservice.domain.value_objects.AccountStatus;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class AccountStatusTest {

    private static final String NOW = "2026-12-01T00:00:00Z";
    private static final String PLUS_5_DAYS = "2026-12-06T00:00:00Z";
    private static final String PLUS_10_DAYS = "2026-12-11T00:00:00Z";
    private static final String PLUS_45_DAYS = "2027-01-15T00:00:00Z";
    private static final String PLUS_46_DAYS = "2027-01-16T00:00:00Z";
    private static final String PLUS_120_DAYS = "2027-03-31T00:00:00Z";
    private static final String PLUS_200_DAYS = "2027-06-19T00:00:00Z";
    private static final String PLUS_6_YEARS = "2032-12-01T00:00:00Z";

    private static Stream<String> provideInvalidStatuses() {
        return Stream.of(
            null,
            "",
            " ",
            "   \n \t  ",
            "deleted",
            "admin",
            "123",
            "🗿",
            "act ive",
            "active_"
        );
    }

    @Test
    void shouldCreateInitialActiveStatusWithoutTimestamps() throws DomainException {
        AccountStatus status = AccountStatus.active();

        assertEquals(UserStatusEnum.ACTIVE, status.type());
        assertEquals("active", status.type().value());
        assertTrue(status.isActive());
        assertEquals(Optional.empty(), status.changedAt());
        assertEquals(Optional.empty(), status.deadlineAt());
    }

    @Test
    void shouldCreateReactivatedActiveStatusWithChangedAt() throws DomainException {
        Date now = Date.create(NOW);

        AccountStatus status = AccountStatus.active(now);

        assertEquals(UserStatusEnum.ACTIVE, status.type());
        assertEquals(Optional.of(now), status.changedAt());
        assertEquals(Optional.empty(), status.deadlineAt());
    }

    @Test
    void shouldRejectNullNowWhenCreatingActiveStatusWithTimestamp() {
        DomainException error =
            assertThrows(DomainException.class, () -> AccountStatus.active(null));

        assertEquals(ViolationEnum.MISSING_REQUIRED_FIELD, error.violation());
        assertEquals(AccountStatus.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^AccountStatus\\.active:\\d+$"));
    }

    @Test
    void shouldCreateBannedStatusWithValidDeadline() throws DomainException {
        Date now = Date.create(NOW);
        Date deadline = Date.create(PLUS_45_DAYS);

        AccountStatus status = AccountStatus.banned(now, deadline);

        assertEquals(UserStatusEnum.BANNED, status.type());
        assertTrue(status.isBanned());
        assertEquals(Optional.of(now), status.changedAt());
        assertEquals(Optional.of(deadline), status.deadlineAt());
    }

    @Test
    void shouldRejectBannedStatusWithTooShortDeadline() throws DomainException {
        Date now = Date.create(NOW);
        Date tooShort = Date.create(PLUS_10_DAYS);

        DomainException error =
            assertThrows(DomainException.class, () -> AccountStatus.banned(now, tooShort));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateTransitionDates:\\d+$"));
    }

    @Test
    void shouldRejectBannedStatusWithTooLongDeadline() throws DomainException {
        Date now = Date.create(NOW);
        Date tooLong = Date.create(PLUS_120_DAYS);

        DomainException error =
            assertThrows(DomainException.class, () -> AccountStatus.banned(now, tooLong));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateTransitionDates:\\d+$"));
    }

    @Test
    void shouldCreateSuspendedStatusWithValidDeadline() throws DomainException {
        Date now = Date.create(NOW);
        Date deadline = Date.create(PLUS_10_DAYS);

        AccountStatus status = AccountStatus.suspended(now, deadline);

        assertEquals(UserStatusEnum.SUSPENDED, status.type());
        assertTrue(status.isSuspended());
        assertEquals(Optional.of(now), status.changedAt());
        assertEquals(Optional.of(deadline), status.deadlineAt());
    }

    @Test
    void shouldRejectSuspendedStatusWithTooLongDeadline() throws DomainException {
        Date now = Date.create(NOW);
        Date tooLong = Date.create(PLUS_6_YEARS);

        DomainException error =
            assertThrows(DomainException.class, () -> AccountStatus.suspended(now, tooLong));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateTransitionDates:\\d+$"));
    }

    @Test
    void shouldCreateDeactivatedStatusWithValidDeadline() throws DomainException {
        Date now = Date.create(NOW);
        Date deadline = Date.create(PLUS_45_DAYS);

        AccountStatus status = AccountStatus.deactivated(now, deadline);

        assertEquals(UserStatusEnum.DEACTIVATED, status.type());
        assertTrue(status.isDeactivated());
        assertEquals(Optional.of(now), status.changedAt());
        assertEquals(Optional.of(deadline), status.deadlineAt());
    }

    @Test
    void shouldRejectNullDeadlineWhenDeactivating() throws DomainException {
        Date now = Date.create(NOW);

        DomainException error =
            assertThrows(DomainException.class, () -> AccountStatus.deactivated(now, null));

        assertEquals(ViolationEnum.MISSING_REQUIRED_FIELD, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateTransitionDates:\\d+$"));
    }

    @ParameterizedTest(name = "[{index}] Must restore valid active status: {0}")
    @ValueSource(strings = {"active", "ACTIVE", "  Active  ", "aCtIvE\n"})
    void shouldRestoreValidActiveStatusFromString(String validStatus) throws DomainException {
        AccountStatus status = AccountStatus.restore(validStatus, null, null);

        assertEquals(UserStatusEnum.ACTIVE, status.type());
        assertEquals(Optional.empty(), status.changedAt());
        assertEquals(Optional.empty(), status.deadlineAt());
    }

    @ParameterizedTest(name = "[{index}] Must restore valid restricted status: {0}")
    @ValueSource(strings = {"deactivated", "banned", "suspended", "sUsPeNdEd", " BANNED\n"})
    void shouldRestoreValidRestrictedStatusFromString(String validStatus) throws DomainException {
        Date changedAt = Date.create(NOW);
        Date deadlineAt = Date.create(PLUS_10_DAYS);

        AccountStatus status = AccountStatus.restore(validStatus, changedAt, deadlineAt);

        assertEquals(validStatus.trim().toLowerCase(), status.type().value());
        assertEquals(Optional.of(changedAt), status.changedAt());
        assertEquals(Optional.of(deadlineAt), status.deadlineAt());
    }

    @Test
    void shouldNotApplyCurrentTransitionDurationLimitsRetroactivelyOnRestore() throws DomainException {
        Date changedAt = Date.create(NOW);
        Date shortHistoricalDeadline = Date.create(PLUS_5_DAYS);
        Date longHistoricalDeadline = Date.create(PLUS_200_DAYS);

        AccountStatus shortBan =
            AccountStatus.restore(UserStatusEnum.BANNED, changedAt, shortHistoricalDeadline);
        AccountStatus longBan =
            AccountStatus.restore(UserStatusEnum.BANNED, changedAt, longHistoricalDeadline);

        assertEquals(UserStatusEnum.BANNED, shortBan.type());
        assertEquals(Optional.of(shortHistoricalDeadline), shortBan.deadlineAt());
        assertEquals(UserStatusEnum.BANNED, longBan.type());
        assertEquals(Optional.of(longHistoricalDeadline), longBan.deadlineAt());
    }

    @ParameterizedTest(name = "[{index}] Must reject invalid status {0}")
    @MethodSource("provideInvalidStatuses")
    void shouldThrowExceptionForInvalidStatusesOnRestore(String invalidStatus) {
        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountStatus.restore(invalidStatus, null, null)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(AccountStatus.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^AccountStatus\\.parseType:\\d+$"));
    }

    @Test
    void shouldRejectNullStatusEnumOnRestore() {
        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountStatus.restore((UserStatusEnum) null, null, null)
        );

        assertEquals(ViolationEnum.INVARIANT_VIOLATION, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateInvariants:\\d+$"));
    }

    @Test
    void shouldRejectActiveStatusWithDeadlineOnRestore() throws DomainException {
        Date deadline = Date.create(PLUS_10_DAYS);

        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountStatus.restore(UserStatusEnum.ACTIVE, null, deadline)
        );

        assertEquals(ViolationEnum.INVARIANT_VIOLATION, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateInvariants:\\d+$"));
    }

    @Test
    void shouldRejectRestrictedStatusWithoutChangedAtOnRestore() throws DomainException {
        Date deadline = Date.create(PLUS_10_DAYS);

        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountStatus.restore(UserStatusEnum.BANNED, null, deadline)
        );

        assertEquals(ViolationEnum.INVARIANT_VIOLATION, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateInvariants:\\d+$"));
    }

    @Test
    void shouldRejectRestrictedStatusWithDeadlineBeforeChangedAtOnRestore() throws DomainException {
        Date changedAt = Date.create(PLUS_10_DAYS);
        Date deadline = Date.create(NOW);

        DomainException error = assertThrows(
            DomainException.class,
            () -> AccountStatus.restore(UserStatusEnum.SUSPENDED, changedAt, deadline)
        );

        assertEquals(ViolationEnum.INVARIANT_VIOLATION, error.violation());
        assertTrue(error.origin().matches("^AccountStatus\\.validateInvariants:\\d+$"));
    }

    @Test
    void shouldEvaluateDeadlineExpirationAtExactInstantAndAfter() throws DomainException {
        Date changedAt = Date.create(NOW);
        Date deadline = Date.create(PLUS_45_DAYS);
        AccountStatus banned = AccountStatus.banned(changedAt, deadline);

        assertFalse(banned.isDeadlineExpired(Date.create(PLUS_10_DAYS)));
        assertTrue(banned.isDeadlineExpired(Date.create(PLUS_45_DAYS)));
        assertTrue(banned.isDeadlineExpired(Date.create(PLUS_46_DAYS)));
        assertFalse(AccountStatus.active().isDeadlineExpired(Date.create(NOW)));
    }

    @Test
    void shouldRejectNullNowInIsDeadlineExpired() throws DomainException {
        AccountStatus status = AccountStatus.active();

        assertThrows(NullPointerException.class, () -> status.isDeadlineExpired(null));
    }

    @Test
    void shouldResolveStatusEnumFromValue() {
        assertEquals(Optional.of(UserStatusEnum.ACTIVE), UserStatusEnum.fromValue(" active "));
        assertEquals(Optional.of(UserStatusEnum.BANNED), UserStatusEnum.fromValue("BANNED"));
        assertEquals(Optional.empty(), UserStatusEnum.fromValue(null));
        assertEquals(Optional.empty(), UserStatusEnum.fromValue("   "));
        assertEquals(Optional.empty(), UserStatusEnum.fromValue("unknown"));
    }

    @Test
    void shouldValidateDurationRangeConstraints() {
        assertThrows(
            IllegalStateException.class,
            () -> DefaultDurationTimeRule.validateRange("TEST", Duration.ZERO, Duration.ofDays(1))
        );
        assertThrows(
            IllegalStateException.class,
            () -> DefaultDurationTimeRule.validateRange(
                "TEST",
                Duration.ofDays(-1),
                Duration.ofDays(1)
            )
        );
        assertThrows(
            IllegalStateException.class,
            () -> DefaultDurationTimeRule.validateRange(
                "TEST",
                Duration.ofDays(10),
                Duration.ofDays(5)
            )
        );
    }

    @Test
    void shouldConsiderStatusesWithSameValuesEquals() throws DomainException {
        Date changedAt = Date.create(NOW);
        Date deadline = Date.create(PLUS_45_DAYS);

        AccountStatus first = AccountStatus.banned(changedAt, deadline);
        AccountStatus second = AccountStatus.restore(" BANNED ", changedAt, deadline);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldNotConsiderStatusesWithDifferentValuesEquals() throws DomainException {
        Date changedAt = Date.create(NOW);
        Date deadline = Date.create(PLUS_45_DAYS);

        AccountStatus first = AccountStatus.active();
        AccountStatus second = AccountStatus.suspended(changedAt, deadline);

        assertNotEquals(first, second);
    }
}
