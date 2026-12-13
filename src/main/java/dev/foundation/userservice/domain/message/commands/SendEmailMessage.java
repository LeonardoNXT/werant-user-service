package dev.foundation.userservice.domain.message.commands;

import java.util.Map;

public record SendEmailMessage(String templateId, String versionId, String RecipientId,
                               Map<Record, String> fields) {
}
