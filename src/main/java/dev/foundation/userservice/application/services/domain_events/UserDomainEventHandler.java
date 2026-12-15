package dev.foundation.userservice.application.services.domain_events;

import dev.foundation.userservice.application.ports.UserNotificationPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class UserDomainEventHandler implements DomainEventHandler<User> {

    private final Map<Class<? extends DomainEvent<?>>, BiConsumer<User, DomainEvent<?>>> handlers;

    private UserDomainEventHandler(UserNotificationPort notificationPort) {
        Objects.requireNonNull(notificationPort, "notificationPort");

        Map<Class<? extends DomainEvent<?>>, BiConsumer<User, DomainEvent<?>>> map =
            new HashMap<>();

        register(map, CreateUserEvent.class, notificationPort::sendWelcomeNotification);
        register(map, BanUserEvent.class, notificationPort::sendBanNotification);
        register(map, SuspendUserEvent.class, notificationPort::sendSuspensionNotification);
        register(map, DeactivateUserEvent.class, notificationPort::sendDeactivationNotification);
        register(map, ReactivateUserEvent.class, notificationPort::sendReactivationNotification);
        register(map, ChangeEmailEvent.class, notificationPort::sendEmailChangeNotification);
        register(
            map,
            ChangePhoneNumberEvent.class,
            notificationPort::sendPhoneNumberChangeNotification
        );
        register(map, ChangePasswordEvent.class, notificationPort::sendPasswordChangeNotification);

        this.handlers = Map.copyOf(map);
    }

    public static UserDomainEventHandler create(UserNotificationPort notificationPort) {
        return new UserDomainEventHandler(notificationPort);
    }

    @Override
    public Consumer<List<DomainEvent<?>>> handle(User aggregate) {
        Objects.requireNonNull(aggregate, "aggregate");

        return events -> {
            if (events == null || events.isEmpty()) {
                return;
            }

            for (DomainEvent<?> event : events) {
                if (event == null) {
                    continue;
                }

                BiConsumer<User, DomainEvent<?>> handler = this.handlers.get(event.getClass());
                if (handler != null) {
                    handler.accept(aggregate, event);
                }
            }
        };
    }

    private static <E extends DomainEvent<?>> void register(
        Map<Class<? extends DomainEvent<?>>, BiConsumer<User, DomainEvent<?>>> map,
        Class<E> eventClass,
        BiConsumer<User, E> handler
    ) {
        map.put(eventClass, (user, event) -> handler.accept(user, eventClass.cast(event)));
    }
}
