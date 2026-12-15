package dev.foundation.userservice.application.commands.retry;

import dev.foundation.userservice.application.functional.ThrowingSupplier;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

public final class OptimisticLockingRetry {
    private static final int RETRY_LIMIT = 5;

    private OptimisticLockingRetry() {
    }

    public static <T> T execute(
        Class<?> type,
        ThrowingSupplier<T, SystemException> pipeline
    ) throws SystemException {
        return attempt(0, type, pipeline);
    }

    private static <T> T attempt(
        int retryCount,
        Class<?> type,
        ThrowingSupplier<T, SystemException> pipeline
    ) throws SystemException {
        try {
            return pipeline.get();
        } catch (InfrastructureException e) {
            if (e.violation() != ViolationEnum.OPTIMISTIC_LOCK_CONFLICT) {
                throw e;
            }

            if (retryCount >= RETRY_LIMIT) {
                throw new ApplicationException(
                    "The aggregate was concurrently modified by another transaction.",
                    type.getSimpleName(),
                    OriginResolver.currentMethod(),
                    ViolationEnum.OPTIMISTIC_LOCK_CONFLICT
                );
            }
            return attempt(retryCount + 1, type, pipeline);
        }
    }
}
