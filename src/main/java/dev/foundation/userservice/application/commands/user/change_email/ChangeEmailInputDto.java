package dev.foundation.userservice.application.commands.user.change_email;

public record ChangeEmailInputDto(String actorUserId, String affectedUserId, String newEmail) {
}
