package dev.foundation.userservice.infrastructure.outbox;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.infrastructure.db.models.Outbox;

import java.util.List;

public interface OutboxCommandRegistry<T extends AggregateRoot> {

    List<Outbox> buildCommands(T aggregate, DomainEvent<?> event, OutboxBuildContext context);

}
