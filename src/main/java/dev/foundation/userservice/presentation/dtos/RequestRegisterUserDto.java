package dev.foundation.userservice.presentation.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequestRegisterUserDto(
    @NotBlank(message = "Name is required.") @Size(max = 100, message = "Name must contain at " +
        "most 100 characters.") String name,

    @NotBlank(message = "Username is required.") @Size(max = 50, message = "Username must contain" +
        " at most 50 characters.") String username,

    @NotBlank(message = "Email is required.") @Email(message = "Email has an invalid format.") @Size(max = 150, message = "Email must contain at most 150 characters.") String email,
    String phoneNumber,

    @NotBlank(message = "Password is required.") @Size(min = 8, max = 128, message = "Password " +
        "must contain between 8 and 128 characters.") String password) {
}
