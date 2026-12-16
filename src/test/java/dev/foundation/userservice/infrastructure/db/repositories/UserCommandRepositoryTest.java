package dev.foundation.userservice.infrastructure.db.repositories;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.IdGeneratorPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.entities.payloads.BanUserEventPayload;
import dev.foundation.userservice.domain.events.entities.payloads.CreateUserEventPayload;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.entities.UserEntity;
import dev.foundation.userservice.infrastructure.db.mappers.UserMapper;
import dev.foundation.userservice.infrastructure.db.repositories.commands.UserCommandPipelineAdapter;
import dev.foundation.userservice.infrastructure.db.repositories.commands.UserCommandRepository;
import dev.foundation.userservice.infrastructure.notifications.NotificationCommandPayload;
import dev.foundation.userservice.infrastructure.notifications.UserNotificationCommandBuilders;
import dev.foundation.userservice.infrastructure.outbox.AggregateOutboxPipeline;
import dev.foundation.userservice.infrastructure.outbox.user.UserCommandOutboxRegistry;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserCommandRepositoryTest {

    private final EntityManager entityManager = mock(EntityManager.class);
    private final IdGeneratorPort idGeneratorPort = mock(IdGeneratorPort.class);
    private final JsonPort jsonPort = mock(JsonPort.class);
    private final ClockPort clockPort = mock(ClockPort.class);

    private UserCommandPipelineAdapter createPipelineAdapter() {
        UserCommandOutboxRegistry registry =
            UserCommandOutboxRegistry.create(new UserNotificationCommandBuilders());
        AggregateOutboxPipeline<User> pipeline =
            AggregateOutboxPipeline.create(registry, idGeneratorPort, jsonPort, clockPort);
        UserCommandRepository repository = UserCommandRepository.create(entityManager);
        return UserCommandPipelineAdapter.create(repository, pipeline);
    }

    @Test
    void shouldPersistUserEventAndNotificationCommandAtomically() throws Exception {
        Date createdAt = Date.create("2026-12-01T00:00:00Z");
        Date outboxDate = Date.create("2026-12-01T00:00:01Z");
        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID commandId = UUID.randomUUID();

        when(clockPort.nowIso8601()).thenReturn(outboxDate);
        when(idGeneratorPort.generate()).thenReturn(commandId);
        when(jsonPort.stringfy(any(CreateUserEventPayload.class)))
            .thenReturn("{\"username\":\"leonardox\",\"email\":\"leo@email.com\"}");
        when(jsonPort.stringfy(any(NotificationCommandPayload.class)))
            .thenReturn("{\"template\":\"user.welcome\"}");

        User user = User.create(
            userId,
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            Email.create("leo@email.com"),
            PhoneNumber.create("21999999999"),
            HashedPassword.create("$2a$10$hashedpassword"),
            null,
            createdAt,
            createdAt,
            eventId
        );

        createPipelineAdapter().persist(user);

        ArgumentCaptor<Object> persistedCaptor = ArgumentCaptor.forClass(Object.class);
        verify(entityManager, times(3)).persist(persistedCaptor.capture());
        verify(entityManager).flush();

        List<Object> persisted = persistedCaptor.getAllValues();
        assertInstanceOf(UserEntity.class, persisted.get(0));
        assertInstanceOf(OutboxEntity.class, persisted.get(1));
        assertInstanceOf(OutboxEntity.class, persisted.get(2));

        OutboxEntity eventOutbox = (OutboxEntity) persisted.get(1);
        assertEquals(eventId, eventOutbox.getId());
        assertNull(eventOutbox.getCausationId());
        assertEquals(userId, eventOutbox.getAggregateId());
        assertEquals("create", eventOutbox.getMessageType());
        assertEquals("event", eventOutbox.getMessageKind());
        assertEquals("user", eventOutbox.getAggregateType());
        assertEquals("{\"username\":\"leonardox\",\"email\":\"leo@email.com\"}", eventOutbox.getPayload());
        assertEquals("pending", eventOutbox.getStatus());
        assertEquals(outboxDate.value(), eventOutbox.getCreatedAt());

        OutboxEntity commandOutbox = (OutboxEntity) persisted.get(2);
        assertEquals(commandId, commandOutbox.getId());
        assertEquals(eventId, commandOutbox.getCausationId());
        assertEquals(userId, commandOutbox.getAggregateId());
        assertEquals(UserNotificationCommandBuilders.SEND_NOTIFICATION_COMMAND, commandOutbox.getMessageType());
        assertEquals("command", commandOutbox.getMessageKind());
        assertEquals("user", commandOutbox.getAggregateType());
        assertEquals("{\"template\":\"user.welcome\"}", commandOutbox.getPayload());
        assertEquals("pending", commandOutbox.getStatus());
        assertEquals(outboxDate.value(), commandOutbox.getCreatedAt());
    }

    @Test
    void shouldSaveAggregateWithDomainEventAndCommandOutboxMessages() throws Exception {
        Date createdAt = Date.create("2026-12-01T00:00:00Z");
        Date banDate = Date.create("2026-12-02T00:00:00Z");
        Date deadline = Date.create("2027-01-15T00:00:00Z");
        Date outboxDate = Date.create("2026-12-02T00:00:01Z");

        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID banEventId = UUID.randomUUID();
        UUID commandId = UUID.randomUUID();

        when(clockPort.nowIso8601()).thenReturn(outboxDate);
        when(idGeneratorPort.generate()).thenReturn(commandId);
        when(jsonPort.stringfy(any(BanUserEventPayload.class)))
            .thenReturn("{\"reason\":\"policy violation\"}");
        when(jsonPort.stringfy(any(NotificationCommandPayload.class)))
            .thenReturn("{\"template\":\"user.banned\"}");

        User restored = User.restore(
            userId,
            Name.create("Leonardo Silva"),
            Username.create("leonardox"),
            AccountStatus.active(),
            AccountContact.create(Email.create("leo@email.com"), null),
            UserVersion.create(0),
            HashedPassword.create("$2a$10$hashedpassword"),
            null,
            createdAt,
            createdAt
        );

        BanUserEventPayload payload = new BanUserEventPayload(actorId, userId, "policy violation");
        User banned = restored.ban(deadline, banEventId, payload, banDate);

        when(entityManager.merge(any(UserEntity.class))).thenReturn(UserMapper.toOrm(banned));

        User saved = createPipelineAdapter().save(banned);

        assertEquals(userId, saved.id());
        verify(jsonPort).stringfy(payload);

        ArgumentCaptor<OutboxEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(entityManager, times(2)).persist(outboxCaptor.capture());
        verify(entityManager).flush();

        List<OutboxEntity> outboxes = outboxCaptor.getAllValues();
        OutboxEntity eventOutbox = outboxes.get(0);
        assertEquals(banEventId, eventOutbox.getId());
        assertNull(eventOutbox.getCausationId());
        assertEquals("ban", eventOutbox.getMessageType());
        assertEquals("event", eventOutbox.getMessageKind());
        assertEquals("{\"reason\":\"policy violation\"}", eventOutbox.getPayload());

        OutboxEntity commandOutbox = outboxes.get(1);
        assertEquals(commandId, commandOutbox.getId());
        assertEquals(banEventId, commandOutbox.getCausationId());
        assertEquals(UserNotificationCommandBuilders.SEND_NOTIFICATION_COMMAND, commandOutbox.getMessageType());
        assertEquals("command", commandOutbox.getMessageKind());
        assertEquals("{\"template\":\"user.banned\"}", commandOutbox.getPayload());
    }
}
