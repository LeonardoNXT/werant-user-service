package dev.foundation.userservice.application.services.OutboxCreate;

import dev.foundation.userservice.domain.entities.Outbox;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.value_objects.Date;

import java.util.List;

public class OutboxCreateService {
    public static <T extends DomainEvent<?>> List<Outbox> execute(List<T> events, Date date) {
        return events.stream().map(event -> Outbox.create(event, date)).toList();
    }
}
