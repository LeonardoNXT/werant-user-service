package dev.foundation.userservice.application.ports;

import dev.foundation.userservice.errors.InfrastructureException;

public interface JsonPort {
    String stringfy(Object o);

    <T> T toClass(String content, Class<T> type) throws InfrastructureException;
}
