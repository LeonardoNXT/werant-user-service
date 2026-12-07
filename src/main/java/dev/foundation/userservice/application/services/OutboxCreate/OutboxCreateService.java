package dev.foundation.userservice.application.services.OutboxCreate;

import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.message.Message;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.List;

public class OutboxCreateService {
    public static <T extends Message> List<Outbox> execute(List<T> messages, Date date) {
        return messages.stream().map(message -> Outbox.create(message, date)).toList();
    }
}
