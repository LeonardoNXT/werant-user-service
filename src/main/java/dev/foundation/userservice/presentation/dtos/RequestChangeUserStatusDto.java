package dev.foundation.userservice.presentation.dtos;

import dev.foundation.userservice.application.commands.user.changeStatus.StatusTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestChangeUserStatusDto(
    @NotBlank(message = "Status is required") @Size(max = 100) StatusTypeEnum status,
    @NotBlank(message = "User ID is required") String userId,
    @NotBlank(message = "Reason is required") String reason) {
}
