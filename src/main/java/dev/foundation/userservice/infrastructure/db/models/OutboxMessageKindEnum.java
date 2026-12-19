package dev.foundation.userservice.infrastructure.db.models;

public enum OutboxMessageKindEnum {
    EVENT("event"),
    COMMAND("command");

    private final String value;

    OutboxMessageKindEnum(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }
}
