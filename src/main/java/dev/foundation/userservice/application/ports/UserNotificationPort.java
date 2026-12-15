package dev.foundation.userservice.application.ports;

import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.entities.*;

public interface UserNotificationPort {

    void sendWelcomeNotification(User user, CreateUserEvent event);

    void sendBanNotification(User user, BanUserEvent event);

    void sendSuspensionNotification(User user, SuspendUserEvent event);

    void sendDeactivationNotification(User user, DeactivateUserEvent event);

    void sendReactivationNotification(User user, ReactivateUserEvent event);

    void sendEmailChangeNotification(User user, ChangeEmailEvent event);

    void sendPhoneNumberChangeNotification(User user, ChangePhoneNumberEvent event);

    void sendPasswordChangeNotification(User user, ChangePasswordEvent event);
}
