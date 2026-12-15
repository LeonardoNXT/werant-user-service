package dev.foundation.userservice.infrastructure.notifications;

import dev.foundation.userservice.application.ports.UserNotificationPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.entities.*;

public class UserNotificationAdapter implements UserNotificationPort {

    @Override
    public void sendWelcomeNotification(User user, CreateUserEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendBanNotification(User user, BanUserEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendSuspensionNotification(User user, SuspendUserEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendDeactivationNotification(User user, DeactivateUserEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendReactivationNotification(User user, ReactivateUserEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendEmailChangeNotification(User user, ChangeEmailEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendPhoneNumberChangeNotification(User user, ChangePhoneNumberEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }

    @Override
    public void sendPasswordChangeNotification(User user, ChangePasswordEvent event) {
        // Placeholder adapter: notification transport and templates will be implemented in infrastructure.
    }
}
