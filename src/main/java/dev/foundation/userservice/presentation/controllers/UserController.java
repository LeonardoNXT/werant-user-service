package dev.foundation.userservice.presentation.controllers;

import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusInput;
import dev.foundation.userservice.application.commands.user.change_status.ChangeStatusUsecase;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserInputDto;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserOutputDto;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserUsecase;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.presentation.dtos.RequestChangeUserStatusDto;
import dev.foundation.userservice.presentation.dtos.RequestRegisterUserDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController()
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final CreateUserUsecase createUserUsecase;
    private final ChangeStatusUsecase changeStatusUsecase;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces =
        MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateUserOutputDto> createUser(@Valid @RequestBody RequestRegisterUserDto requestRegisterUserDto) throws SystemException {
        CreateUserInputDto input = new CreateUserInputDto(
            requestRegisterUserDto.name(),
            requestRegisterUserDto.username(),
            requestRegisterUserDto.email(),
            Optional.ofNullable(requestRegisterUserDto.phoneNumber()),
            requestRegisterUserDto.password()
        );
        CreateUserOutputDto createUserOutputDto = this.createUserUsecase.execute(input);

        return ResponseEntity.status(HttpStatus.CREATED).body(createUserOutputDto);
    }

    @PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces =
        MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> changeUserStatus(@Valid @RequestBody RequestChangeUserStatusDto requestChangeUserStatusDto) throws SystemException {
        ChangeStatusInput input = new ChangeStatusInput(
            requestChangeUserStatusDto.status(),
            "xxxxxxxxxx-xxxxxxxxxx-xxxxxxxxxx", // pendente de mudança ao extrair o token
            requestChangeUserStatusDto.statusDeadlineAt(),
            requestChangeUserStatusDto.userId(),
            requestChangeUserStatusDto.reason()
        );

        return ResponseEntity.status(HttpStatus.OK).body(changeStatusUsecase.execute(input));
    }
}
