package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.domain.enums.PermissionStatusEnum;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.time.Instant;
import java.util.Optional;

public class PermissionStatus {
    private final String status;
    private final Date deprecatedAt;
    private final Date retiredAt;

    private PermissionStatus(
        String status,
        Date deprecatedAt,
        Date retiredAt
    ) throws DomainException {
        validateInvariants(status, deprecatedAt, retiredAt);

        this.status = status;
        this.deprecatedAt = deprecatedAt;
        this.retiredAt = retiredAt;
    }

    public static PermissionStatus create(String status) throws DomainException {
        Optional<PermissionStatusEnum> statusEnum = PermissionStatusEnum.fromValue(status);

        if (statusEnum.isEmpty()) {
            throw exception("Invalid Status", ViolationEnum.INVALID_ARGUMENT);
        }

        return new PermissionStatus(status, null, null);
    }

    public static PermissionStatus restore(
        String status,
        Date retiredAt,
        Date deprecatedAt
    ) throws DomainException {
        Optional<PermissionStatusEnum> statusEnum = PermissionStatusEnum.fromValue(status);


    }

    private static DomainException exception(String message, ViolationEnum violationEnum) {
        return new DomainException(
            message,
            PermissionStatus.class.getSimpleName(),
            OriginResolver.callerMethod(),
            violationEnum
        );
    }

    private void validateInvariants(
        String status,
        Date deprecatedAt,
        Date retiredAt
    ) throws DomainException {
        if (status == null && (retiredAt != null || deprecatedAt != null)) {
            throw exception(
                "retiredAt and deprecatedAt cannot be filled when the status is null.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (PermissionStatusEnum.RETIRED.value().equals(status) &&
            retiredAt.value().isAfter(Instant.now())) {
            throw exception(
                "A permission cannot be retired before its retirement date.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if ((PermissionStatusEnum.DEPRECATED.value().equals(status)) && deprecatedAt == null) {
            throw exception(
                "deprecatedAt cannot be null when the status is deprecated",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (PermissionStatusEnum.RETIRED.value().equals(status) &&
            (deprecatedAt == null || retiredAt == null)) {
            throw exception(
                "deprecatedAt and retiredAt cannot be null when the status is retired.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (PermissionStatusEnum.ACTIVE.value().equals(status) &&
            (deprecatedAt != null || retiredAt != null)) {
            throw exception(
                "deprecatedAt and retiredAt cannot be filled when the status is active",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        // we could've scheduled tasks to retire or deprecate on the future.


        if (PermissionStatusEnum.RETIRED.value().equals(this.status) &&
            (PermissionStatusEnum.ACTIVE.value().equals(status) ||
                PermissionStatusEnum.DEPRECATED.value().equals(status))) {
            throw exception(
                "the status is already retired and cannot be reactivated or deprecated.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }

        if (deprecatedAt != null && retiredAt != null &&
            !deprecatedAt.value().isBefore(retiredAt.value())) {
            throw exception(
                "deprecatedAt must precede retiredAt.",
                ViolationEnum.INVARIANT_VIOLATION
            );
        }
    }
}
