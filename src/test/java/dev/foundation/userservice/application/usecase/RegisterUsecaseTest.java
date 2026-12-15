package dev.foundation.userservice.application.usecase;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.PasswordHasherPort;
import dev.foundation.userservice.application.ports.UserCommandRepositoryPort;
import dev.foundation.userservice.application.ports.UserNotificationPort;
import dev.foundation.userservice.application.services.domain_events.UserDomainEventHandler;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserInputDto;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserOutputDto;
import dev.foundation.userservice.application.commands.user.register.create_user.CreateUserUsecase;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.entities.CreateUserEvent;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.domain.value_objects.HashedPassword;
import dev.foundation.userservice.domain.value_objects.Password;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.errors.SystemException;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.types.ViolationEnum;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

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

    private final UserNotificationPort userNotificationPort = mock(UserNotificationPort.class);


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
            clockPort,
            UserDomainEventHandler.create(userNotificationPort)
        );
    }

    private CreateUserInputDto createInput() {
        return new CreateUserInputDto(
            NAME,
            USERNAME,
            EMAIL,
            Optional.of(PHONE),
            PASSWORD
        );
    }

    private void mockDefaultDependencies() throws SystemException {

        Date date = Date.create(DATE);

        when(idGeneratorPort.generate()).thenReturn(USER_ID, EVENT_ID);

        when(clockPort.nowIso8601()).thenReturn(date);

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

        verify(clockPort, times(1)).nowIso8601();
    }


    /*
     * -------------------------------------------------------------------------
     * Persistence
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldPersistUser() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(any(User.class));
    }


    @Test
    void shouldPersistUserWithSingleCreateDomainEvent() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            argThat(user -> user.allDomainEvents().size() == 1 &&
                user.allDomainEvents().getFirst().aggregateId().equals(USER_ID) &&
                user.allDomainEvents().getFirst().eventId().equals(EVENT_ID))
        );
    }


    @Test
    void shouldPersistUserWithGeneratedId() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            argThat(user -> user.id().equals(USER_ID))
        );
    }


    /*
     * -------------------------------------------------------------------------
     * Initial contact verification state
     * -------------------------------------------------------------------------
     */

    @Test
    void shouldRegisterUserWithUnverifiedContact() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        verify(userCommandRepositoryPort).persist(
            argThat(user -> !user.contact().isEmailVerified() &&
                !user.contact().isPhoneNumberVerified())
        );
    }

    @Test
    void shouldDispatchWelcomeNotificationAfterPersistenceCommits() throws Exception {

        mockDefaultDependencies();

        CreateUserUsecase usecase = createUsecase();

        usecase.execute(createInput());

        InOrder inOrder = inOrder(userCommandRepositoryPort, userNotificationPort);
        inOrder.verify(userCommandRepositoryPort).persist(any(User.class));
        inOrder.verify(userNotificationPort)
            .sendWelcomeNotification(any(User.class), any(CreateUserEvent.class));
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
            new CreateUserInputDto("", USERNAME, EMAIL, Optional.of(PHONE), PASSWORD);

        CreateUserUsecase usecase = createUsecase();

        DomainException error = assertThrows(DomainException.class, () -> usecase.execute(input));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^Name\\.create:\\d+$"));
        assertNull(error.getCause());

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldRejectInvalidUsername() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto(NAME, "", EMAIL, Optional.of(PHONE), PASSWORD);

        CreateUserUsecase usecase = createUsecase();

        DomainException error = assertThrows(DomainException.class, () -> usecase.execute(input));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^Username\\.create:\\d+$"));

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
            PASSWORD
        );

        CreateUserUsecase usecase = createUsecase();

        DomainException error = assertThrows(DomainException.class, () -> usecase.execute(input));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^Email\\.create:\\d+$"));

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldRejectInvalidPassword() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto(NAME, USERNAME, EMAIL, Optional.of(PHONE), "");

        CreateUserUsecase usecase = createUsecase();

        DomainException error = assertThrows(DomainException.class, () -> usecase.execute(input));

        assertEquals(ViolationEnum.INVALID_ARGUMENT, error.violation());
        assertEquals(CreateUserUsecase.class.getSimpleName(), error.locale());
        assertTrue(error.origin().matches("^Password\\.create:\\d+$"));

        verifyNoInteractions(passwordHasherPort);
        verifyNoInteractions(userCommandRepositoryPort);
    }


    @Test
    void shouldNotPersistWhenInputIsInvalid() throws Exception {

        mockDefaultDependencies();

        CreateUserInputDto input =
            new CreateUserInputDto("", USERNAME, EMAIL, Optional.of(PHONE), PASSWORD);

        CreateUserUsecase usecase = createUsecase();

        assertThrows(DomainException.class, () -> usecase.execute(input));

        verify(userCommandRepositoryPort, never()).persist(any(User.class));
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
            "UserCommandRepository.persist:72",
            ViolationEnum.PERSISTENCE_ERROR,
            cause
        );
        doThrow(persistenceError)
            .when(userCommandRepositoryPort)
            .persist(any(User.class));

        CreateUserUsecase usecase = createUsecase();

        InfrastructureException error =
            assertThrows(InfrastructureException.class, () -> usecase.execute(createInput()));

        assertSame(persistenceError, error);
        assertSame(cause, error.getCause());
        assertSame(rootCause, error.getCause().getCause());
        verifyNoInteractions(userNotificationPort);
    }
}
