package dev.foundation.userservice.application.commands.user.register;
import java.util.Optional;

public record RegisterInputDto(
		String name,
		String username,
		String email,
		Optional<String> phoneNumber,
		String password,
		boolean emailVerified,
		boolean numberVerified
) {

}
