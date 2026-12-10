package dev.foundation.userservice.application.commands.user.change_status;

public record ChangeStatusInput(StatusTypeEnum status, String actorUserId, String affectedUserId,
                                String reason) {
}
