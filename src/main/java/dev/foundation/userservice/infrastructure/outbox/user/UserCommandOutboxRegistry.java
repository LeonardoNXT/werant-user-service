package dev.foundation.userservice.infrastructure.outbox.user;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.*;
import dev.foundation.userservice.infrastructure.notifications.UserNotificationCommandBuilders;
import dev.foundation.userservice.infrastructure.outbox.AbstractOutboxCommandRegistry;
import dev.foundation.userservice.infrastructure.outbox.OutboxCommandBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class UserCommandOutboxRegistry extends AbstractOutboxCommandRegistry<User> {

    private UserCommandOutboxRegistry(
        Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<User, DomainEvent<?>>>> buildersByEvent
    ) {
        super(buildersByEvent);
    }

    public static UserCommandOutboxRegistry create(
        UserNotificationCommandBuilders notificationBuilders
    ) {
        Objects.requireNonNull(notificationBuilders, "notificationBuilders");

        Map<Class<? extends DomainEvent<?>>, List<OutboxCommandBuilder<User, DomainEvent<?>>>> map =
            new HashMap<>();

        registerSingle(map, CreateUserEvent.class, notificationBuilders::buildWelcomeNotification);
        registerSingle(map, BanUserEvent.class, notificationBuilders::buildBanNotification);
        registerSingle(
            map,
            SuspendUserEvent.class,
            notificationBuilders::buildSuspensionNotification
        );
        registerSingle(
            map,
            DeactivateUserEvent.class,
            notificationBuilders::buildDeactivationNotification
        );
        registerSingle(
            map,
            ReactivateUserEvent.class,
            notificationBuilders::buildReactivationNotification
        );
        registerSingle(
            map,
            ChangeEmailEvent.class,
            notificationBuilders::buildEmailChangeNotification
        );
        registerSingle(
            map,
            ChangePhoneNumberEvent.class,
            notificationBuilders::buildPhoneNumberChangeNotification
        );
        registerSingle(
            map,
            ChangePasswordEvent.class,
            notificationBuilders::buildPasswordChangeNotification
        );

        return new UserCommandOutboxRegistry(map);
    }
}
