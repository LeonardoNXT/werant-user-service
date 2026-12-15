package dev.foundation.userservice.infrastructure.db.repositories;

import dev.foundation.userservice.application.ports.ClockPort;
import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.domain.entities.User;
import dev.foundation.userservice.domain.events.entities.payloads.BanUserEventPayload;
import dev.foundation.userservice.domain.value_objects.*;
import dev.foundation.userservice.infrastructure.db.entities.OutboxEntity;
import dev.foundation.userservice.infrastructure.db.entities.UserEntity;
import dev.foundation.userservice.infrastructure.db.mappers.UserMapper;
import dev.foundation.userservice.infrastructure.db.repositories.commands.UserCommandRepository;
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
    private final JsonPort jsonPort = mock(JsonPort.class);
    private final ClockPort clockPort = mock(ClockPort.class);

    @Test
    void shouldPersistUserAndOutboxRecordsAtomically() throws Exception {
        Date createdAt = Date.create("2026-12-01T00:00:00Z");
        Date outboxDate = Date.create("2026-12-01T00:00:01Z");
        when(clockPort.nowIso8601()).thenReturn(outboxDate);

        UUID userId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();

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

        UserCommandRepository repository =
            UserCommandRepository.create(entityManager, jsonPort, clockPort);

        repository.persist(user);

        ArgumentCaptor<Object> persistedCaptor = ArgumentCaptor.forClass(Object.class);
        verify(entityManager, times(2)).persist(persistedCaptor.capture());
        verify(entityManager).flush();

        List<Object> persisted = persistedCaptor.getAllValues();
        assertInstanceOf(UserEntity.class, persisted.get(0));
        assertInstanceOf(OutboxEntity.class, persisted.get(1));

        OutboxEntity outbox = (OutboxEntity) persisted.get(1);
        assertEquals(eventId, outbox.getId());
        assertEquals(userId, outbox.getAggregateId());
        assertEquals("create", outbox.getEventType());
        assertEquals("user", outbox.getAggregateType());
        assertEquals("{}", outbox.getPayload());
        assertEquals("pending", outbox.getStatus());
        assertEquals(outboxDate.value(), outbox.getCreatedAt());
    }

    @Test
    void shouldSerializeTypedPayloadWhenSavingAggregate() throws Exception {
        Date createdAt = Date.create("2026-12-01T00:00:00Z");
        Date banDate = Date.create("2026-12-02T00:00:00Z");
        Date deadline = Date.create("2027-01-15T00:00:00Z");
        Date outboxDate = Date.create("2026-12-02T00:00:01Z");

        when(clockPort.nowIso8601()).thenReturn(outboxDate);
        when(jsonPort.stringfy(any(BanUserEventPayload.class)))
            .thenReturn("{\"reason\":\"policy violation\"}");

        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID banEventId = UUID.randomUUID();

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

        UserCommandRepository repository =
            UserCommandRepository.create(entityManager, jsonPort, clockPort);

        User saved = repository.save(banned);

        assertEquals(userId, saved.id());
        verify(jsonPort).stringfy(payload);

        ArgumentCaptor<OutboxEntity> outboxCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(entityManager).persist(outboxCaptor.capture());
        verify(entityManager).flush();

        OutboxEntity outbox = outboxCaptor.getValue();
        assertEquals(banEventId, outbox.getId());
        assertEquals("ban", outbox.getEventType());
        assertEquals("{\"reason\":\"policy violation\"}", outbox.getPayload());
    }
}
