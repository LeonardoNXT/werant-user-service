package dev.foundation.userservice.domain.message;

public abstract class MessagePayload<T> {
    private final T payload;

    protected MessagePayload(T payload) {
        this.payload = payload;
    }

    public T payload() {
        return this.payload;
    }
}
