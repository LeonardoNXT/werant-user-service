package dev.foundation.userservice.infrastructure.db.repositories.queries;

import dev.foundation.userservice.application.ports.UserQueryRepositoryPort;
import dev.foundation.userservice.errors.InfrastructureException;
import dev.foundation.userservice.infrastructure.db.repositories.Repository;
import jakarta.persistence.EntityManager;

public class UserQueryRepository
		extends Repository implements UserQueryRepositoryPort {

	private UserQueryRepository(EntityManager entityManager) {
		super(entityManager);
	}

	public static UserQueryRepository create(EntityManager entityManager) {
		return new UserQueryRepository(entityManager);
	}

	private InfrastructureException exception(
			String message,
			String violation,
			int code
	) {
		return new InfrastructureException(
				message,
				UserQueryRepository.class.getSimpleName(),
				violation,
				code
		);
	}
}