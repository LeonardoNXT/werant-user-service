package dev.foundation.userservice.application.commands.user.changeStatus;

public record ChangeStatusInput(StatusTypeEnum status, String userId, String reason) {
}
