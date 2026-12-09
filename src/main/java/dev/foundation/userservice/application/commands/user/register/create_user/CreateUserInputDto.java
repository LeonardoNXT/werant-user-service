package dev.foundation.userservice.application.commands.user.register.create_user;

import java.util.Optional;

public record CreateUserInputDto(String name, String username, String email,
                                 Optional<String> phoneNumber, String password,
                                 boolean emailVerified, boolean numberVerified) {

}
