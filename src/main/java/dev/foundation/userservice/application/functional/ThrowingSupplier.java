package dev.foundation.userservice.application.functional;

import dev.foundation.userservice.errors.SystemException;

@FunctionalInterface
public interface ThrowingSupplier<T, E extends SystemException> {
    T get() throws E;
}
