package dev.foundation.userservice.presentation.controllers;

import dev.foundation.userservice.application.commands.user.register.RegisterInputDto;
import dev.foundation.userservice.application.commands.user.register.RegisterOutputDto;
import dev.foundation.userservice.application.commands.user.register.RegisterUsecase;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.presentation.dtos.RequestChangeUserStatusDto;
import dev.foundation.userservice.presentation.dtos.RequestRegisterUserDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController()
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final RegisterUsecase registerUsecase;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces =
        MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RegisterOutputDto> createUser(@Valid @RequestBody RequestRegisterUserDto requestRegisterUserDto) throws SystemException {
        RegisterInputDto input = new RegisterInputDto(
            requestRegisterUserDto.name(),
            requestRegisterUserDto.username(),
            requestRegisterUserDto.email(),
            Optional.ofNullable(requestRegisterUserDto.phoneNumber()),
            requestRegisterUserDto.password(),
            false,
            false
        );
        RegisterOutputDto registerOutputDto = this.registerUsecase.execute(input);

        return ResponseEntity.status(HttpStatus.CREATED).body(registerOutputDto);
    }

    @PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces =
        MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> changeUserStatus(@Valid @RequestBody RequestChangeUserStatusDto requestChangeUserStatusDto) throws SystemException {
        return null;
    }
}
