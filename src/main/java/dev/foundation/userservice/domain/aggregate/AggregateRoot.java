package dev.foundation.userservice.domain.aggregate;

import dev.foundation.userservice.domain.events.DomainEvent;

import java.util.ArrayList;
import java.util.List;

public class AggregateRoot {
    private final List<DomainEvent<?>> domainEvents;
    private final List<Enum<?>> domainActions;

    protected AggregateRoot() {
        this.domainEvents = new ArrayList<>();
        this.domainActions = new ArrayList<>();
    }

    protected void addDomainAction(Enum<?> domainAction) {
        this.domainActions.add(domainAction);
    }

    protected void addDomainEvent(DomainEvent<?> domainEvent) {
        this.domainEvents.add(domainEvent);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    public void recoverAllDomainActions(List<Enum<?>> domainActions) {
        this.domainActions.addAll(domainActions);
    }

    public void recoverAllDomainEvents(List<DomainEvent<?>> domainEvents) {
        this.domainEvents.addAll(domainEvents);
    }

    public List<Enum<?>> allDomainActions() {
        return List.copyOf(this.domainActions);
    }

    public List<DomainEvent<?>> allDomainEvents() {
        return List.copyOf(this.domainEvents);
    }


}
