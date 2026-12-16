package dev.foundation.userservice.infrastructure.notifications;

import java.util.Map;
import java.util.UUID;

public record NotificationCommandPayload(
    String template,
    UUID recipientUserId,
    String recipientName,
    String recipientEmail,
    String recipientPhoneNumber,
    Map<String, Object> variables
) {
}
