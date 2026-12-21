package dev.foundation.userservice.presentation.dtos;

import dev.foundation.userservice.application.commands.user.change_status.StatusTypeEnum;
import jakarta.validation.constraints.NotBlank;

public record RequestChangeUserStatusDto(
    @NotBlank(message = "Status Deadline is required") String statusDeadlineAt,
    @NotBlank(message = "Status is required") StatusTypeEnum status,
    @NotBlank(message = "User ID is required") String userId,
    @NotBlank(message = "Reason is required") String reason) {
}
