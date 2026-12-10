package dev.foundation.userservice.application.usecase;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.PasswordHasherPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserInputDto;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserOutputDto;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserUsecase;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.domain.value_objects.HashedPassword;
import dev.foundation.userservice.domain.value_objects.Password;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.ValueObjectException;
import dev.foundation.userservice.errors.types.ExceptionType;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RegisterUsecaseTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID EVENT_ID = UUID.randomUUID();

    private static final String DATE = "2026-12-01T00:00:00Z";

    private static final String NAME = "Leonardo Silva";

    private static final String USERNAME = "leonardox";

    private static final String EMAIL = "leo@email.com";

    private static final String PHONE = "(21) 97981-8980";

    private static final String PASSWORD = "Password123!";

    private static final String HASHED_PASSWORD = "$2a$10$hashedpassword";

    private final UserCommandRepositoryPort userCommandRepositoryPort =
        mock(UserCommandRepositoryPort.class);

    private final PasswordHasherPort passwordHasherPort = mock(PasswordHasherPort.class);

    private final IdGeneratorPort idGeneratorPort = mock(IdGeneratorPort.class);

    private final ClockPort clockPort = mock(ClockPort.class);


    /*
     * -------------------------------------------------------------------------
     * Fixtures
     * -------------------------------------------------------------------------
     */

    private CreateUserUsecase createUsecase() {
        return CreateUserUsecase.create(
            userCommandRepositoryPort,
            passwordHasherPort,
            idGeneratorPort,
            clockPort
        );
    }

    private CreateUserInputDto createInput() {
        return new CreateUserInputDto(
            NAME,
            USERNAME,
            EMAIL,
            Optional.of(PHONE),
            PASSWORD,
            false,
            false
        );
    }

    private void mockDefaultDependencies() throws SystemException {

        Date date = Date.create(DATE);

        when(idGeneratorPort.generate()).thenReturn(USER_ID, EVENT_ID);

        when(clockPort.nowIso8601()).thenReturn(date, date);

        when(passwordHasherPort.hash(any(Password.class))).thenReturn(HashedPassword.create(
            HASHED_PASSWORD));
    }


    /*
     * -------------------------------------------------------------------------
     * Creation
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldCreateRegisterUsecase() {

        CreateUserUsecase usecase = createUsecase();

        assertNotNull(usecase);
    }


    /*
     * -------------------------------------------------------------------------
     * Registration
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldRegisterUser() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        CreateUserOutputDto output = usecase.execute(createInput());

        assertNotNull(output);

        assertEquals(USER_ID.toString(), output.id());

        assertEquals(EMAIL, output.email());

        assertEquals("active", output.status());
    }


    @Test
    void shouldGenerateUserIdAndEventId() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(idGeneratorPort, times(2)).generate();
    }


    @Test
    void shouldHashPassword() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(passwordHasherPort).hash(any(Password.class));
    }


    @Test
    void shouldUseCurrentDate() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(clockPort, times(2)).nowIso8601();
    }


    /*
     * -------------------------------------------------------------------------
     * Persistence
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldPersistUserAndOutbox() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(any(User.class), anyList());
    }


    @Test
    void shouldPersistExactlyOneOutbox() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            any(User.class),
            argThat(outboxes -> outboxes.size() == 1)
        );
    }


    @Test
    void shouldPersistUserWithGeneratedId() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            argThat(user -> user.id().equals(USER_ID)),
            anyList()
        );
    }


    /*
     * -------------------------------------------------------------------------
     * User verification flags
     * -------------------------------------------------------------------------
     *
     * The CreateUserInputDto currently exposes two boolean values.
     * The tests below assume:
     *
     *   boolean #1 -> emailVerified
     *   boolean #2 -> numberVerified
     *
     * If your DTO uses another meaning, adjust the fixtures accordingly.
     */

    @Test
    void shouldPreserveEmailVerifiedValue() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input = new CreateUserInputDto(
            NAME,
            USERNAME,
            EMAIL,
            Optional.of(PHONE),
            PASSWORD,
            true,
            false
        );

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(input);

        verify(userCommandRepositoryPort).persist(argThat(User::emailVerified), anyList());
    }


    @Test
    void shouldPreserveNumberVerifiedValue() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input = new CreateUserInputDto(
            NAME,
            USERNAME,
            EMAIL,
            Optional.of(PHONE),
            PASSWORD,
            false,
            true
        );

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(input);

        verify(userCommandRepositoryPort).persist(argThat(User::numberVerified), anyList());
    }


    /*
     * -------------------------------------------------------------------------
     * Outbox
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldCreateOutboxWithPendingStatus() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            any(User.class),
            argThat(outboxes -> outboxes.size() == 1 &&
                outboxes.getFirst().status().equals("pending"))
        );
    }


    @Test
    void shouldCreateOutboxWithUserAggregateId() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            any(User.class),
            argThat(outboxes -> outboxes.size() == 1 &&
                outboxes.getFirst().aggregateId().equals(USER_ID))
        );
    }


    /*
     * -------------------------------------------------------------------------
     * Invalid input
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldRejectInvalidName() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto("", USERNAME, EMAIL, Optional.of(PHONE), PASSWORD, false, false);

        CreateUserUsecase usecase = createUsecase();

        ValueObjectException error = assertThrows(
            ValueObjectException.class,
            () -> usecase.execute(input)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale);
        assertNull(error.getCause());

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldRejectInvalidUsername() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto(NAME, "", EMAIL, Optional.of(PHONE), PASSWORD, false, false);

        CreateUserUsecase usecase = createUsecase();

        ValueObjectException error = assertThrows(
            ValueObjectException.class,
            () -> usecase.execute(input)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale);

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldRejectInvalidEmail() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input = new CreateUserInputDto(
            NAME,
            USERNAME,
            "invalid-email",
            Optional.of(PHONE),
            PASSWORD,
            false,
            false
        );

        CreateUserUsecase usecase = createUsecase();

        ValueObjectException error = assertThrows(
            ValueObjectException.class,
            () -> usecase.execute(input)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale);

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldRejectInvalidPassword() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto(NAME, USERNAME, EMAIL, Optional.of(PHONE), "", false, false);

        CreateUserUsecase usecase = createUsecase();

        ValueObjectException error = assertThrows(
            ValueObjectException.class,
            () -> usecase.execute(input)
        );

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation);
        assertEquals(ExceptionType.INVALID_ARGUMENT, error.code);
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale);

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldNotPersistWhenInputIsInvalid() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto("", USERNAME, EMAIL, Optional.of(PHONE), PASSWORD, false, false);

        CreateUserUsecase usecase = createUsecase();

        assertThrows(ValueObjectException.class, () -> usecase.execute(input));

        verify(userCommandRepositoryPort, never()).persist(any(User.class), anyList());
    }


    /*
     * -------------------------------------------------------------------------
     * Infrastructure errors
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldPropagateInfrastructureException() throws Exception {

        mockDefaultDependencies();

        Throwable rootCause = new IllegalStateException("Database connection closed");
        Throwable cause = new IllegalStateException("Database operation failed", rootCause);
        InfrastructureException persistenceError = new InfrastructureException(
            "Persistence failed",
            "UserCommandRepository",
            ViolationEnum.PERSISTENCE_ERROR,
            ExceptionType.INTERNAL_SERVER_ERROR,
            cause
        );
        doThrow(persistenceError).when(userCommandRepositoryPort).persist(any(User.class), anyList());

        CreateUserUsecase usecase = createUsecase();

        InfrastructureException error = assertThrows(
            InfrastructureException.class,
            () -> usecase.execute(createInput())
        );

        assertSame(persistenceError, error);
        assertSame(cause, error.getCause());
        assertSame(rootCause, error.getCause().getCause());
    }
}
