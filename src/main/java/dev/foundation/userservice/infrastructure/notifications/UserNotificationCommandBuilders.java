package dev.foundation.userservice.infrastructure.notifications;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.DomainEvent;
import dev.foundation.userservice.domain.events.entities.*;
import dev.foundation.userservice.domain.value_objects.PhoneNumber;
import dev.foundation.userservice.infrastructure.db.models.Outbox;
import dev.foundation.userservice.infrastructure.outbox.OutboxBuildContext;

import java.util.LinkedHashMap;
import java.util.Map;

public class UserNotificationCommandBuilders {

    public static final String SEND_NOTIFICATION_COMMAND = "notification.send";

    public static final String TEMPLATE_WELCOME = "user.welcome";
    public static final String TEMPLATE_BAN = "user.banned";
    public static final String TEMPLATE_SUSPENSION = "user.suspended";
    public static final String TEMPLATE_DEACTIVATION = "user.deactivated";
    public static final String TEMPLATE_REACTIVATION = "user.reactivated";
    public static final String TEMPLATE_EMAIL_CHANGE = "user.email_changed";
    public static final String TEMPLATE_PHONE_NUMBER_CHANGE = "user.phone_number_changed";
    public static final String TEMPLATE_PASSWORD_CHANGE = "user.password_changed";

    public Outbox buildWelcomeNotification(
        User user,
        CreateUserEvent event,
        OutboxBuildContext context
    ) {
        return buildNotificationCommand(user, event, TEMPLATE_WELCOME, Map.of(), context);
    }

    public Outbox buildBanNotification(
        User user,
        BanUserEvent event,
        OutboxBuildContext context
    ) {
        Map<String, Object> variables = new LinkedHashMap<>();
        if (event.payload() != null && event.payload().reason() != null) {
            variables.put("reason", event.payload().reason());
        }
        user.status().deadlineAt().map(date -> date.value().toString()).ifPresent(
            deadline -> variables.put("deadlineAt", deadline)
        );

        return buildNotificationCommand(user, event, TEMPLATE_BAN, variables, context);
    }

    public Outbox buildSuspensionNotification(
        User user,
        SuspendUserEvent event,
        OutboxBuildContext context
    ) {
        Map<String, Object> variables = new LinkedHashMap<>();
        if (event.payload() != null && event.payload().reason() != null) {
            variables.put("reason", event.payload().reason());
        }
        user.status().deadlineAt().map(date -> date.value().toString()).ifPresent(
            deadline -> variables.put("deadlineAt", deadline)
        );

        return buildNotificationCommand(user, event, TEMPLATE_SUSPENSION, variables, context);
    }

    public Outbox buildDeactivationNotification(
        User user,
        DeactivateUserEvent event,
        OutboxBuildContext context
    ) {
        Map<String, Object> variables = new LinkedHashMap<>();
        if (event.payload() != null && event.payload().reason() != null) {
            variables.put("reason", event.payload().reason());
        }
        user.status().deadlineAt().map(date -> date.value().toString()).ifPresent(
            deadline -> variables.put("deadlineAt", deadline)
        );

        return buildNotificationCommand(user, event, TEMPLATE_DEACTIVATION, variables, context);
    }

    public Outbox buildReactivationNotification(
        User user,
        ReactivateUserEvent event,
        OutboxBuildContext context
    ) {
        Map<String, Object> variables = new LinkedHashMap<>();
        if (event.payload() != null) {
            if (event.payload().previousStatus() != null) {
                variables.put("previousStatus", event.payload().previousStatus());
            }
            if (event.payload().reason() != null) {
                variables.put("reason", event.payload().reason());
            }
        }

        return buildNotificationCommand(user, event, TEMPLATE_REACTIVATION, variables, context);
    }

    public Outbox buildEmailChangeNotification(
        User user,
        ChangeEmailEvent event,
        OutboxBuildContext context
    ) {
        Map<String, Object> variables = new LinkedHashMap<>();
        if (event.payload() != null && event.payload().reason() != null) {
            variables.put("reason", event.payload().reason());
        }

        return buildNotificationCommand(user, event, TEMPLATE_EMAIL_CHANGE, variables, context);
    }

    public Outbox buildPhoneNumberChangeNotification(
        User user,
        ChangePhoneNumberEvent event,
        OutboxBuildContext context
    ) {
        Map<String, Object> variables = new LinkedHashMap<>();
        if (event.payload() != null && event.payload().reason() != null) {
            variables.put("reason", event.payload().reason());
        }

        return buildNotificationCommand(
            user,
            event,
            TEMPLATE_PHONE_NUMBER_CHANGE,
            variables,
            context
        );
    }

    public Outbox buildPasswordChangeNotification(
        User user,
        ChangePasswordEvent event,
        OutboxBuildContext context
    ) {
        return buildNotificationCommand(user, event, TEMPLATE_PASSWORD_CHANGE, Map.of(), context);
    }

    private Outbox buildNotificationCommand(
        User user,
        DomainEvent<?> event,
        String template,
        Map<String, Object> variables,
        OutboxBuildContext context
    ) {
        NotificationCommandPayload payload = new NotificationCommandPayload(
            template,
            user.id(),
            user.name().value(),
            user.contact().email().value(),
            user.contact().phoneNumber().map(PhoneNumber::value).orElse(null),
            Map.copyOf(variables)
        );

        return context.command(event, SEND_NOTIFICATION_COMMAND, payload);
    }
}
