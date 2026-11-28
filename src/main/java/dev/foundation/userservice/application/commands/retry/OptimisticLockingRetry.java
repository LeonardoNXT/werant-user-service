package dev.foundation.userservice.application.commands.retry;

import dev.foundation.userservice.application.functional.ThrowingSupplier;
import dev.foundation.userservice.errors.ApplicationException;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;

public class OptimisticLockingRetry {
    private static final int RETRY_LIMIT = 5;

    public static <T> T execute(
        ThrowingSupplier<T, SystemException> pipeline,
        int retryCount
    ) throws SystemException {
        try {
            return pipeline.get();
        } catch (InfrastructureException e) {
            if (e.violation.equals("Optimistic Lock Exception")) {
                if (retryCount == RETRY_LIMIT) {
                    throw new ApplicationException(
                        "The aggregate was concurrently modified by another transaction.",
                        OptimisticLockingRetry.class.getSimpleName(),
                        "TOO MANY CONCURRENT UPDATES",
                        409
                    );
                }
                return execute(pipeline, retryCount + 1);
            } else {
                throw e;
            }
        }
    }
}
