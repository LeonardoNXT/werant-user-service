package dev.foundation.userservice.application.commands.user.change_status;

public record ChangeStatusInput(StatusTypeEnum status, String actorUserId, String statusDeadlineAt,
                                String affectedUserId, String reason) {
}
