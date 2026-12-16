package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.domain.enums.ProfilePictureStatusEnum;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Locale;

public class ProfilePictureStatus {
    private final ProfilePictureStatusEnum status;

    private ProfilePictureStatus(ProfilePictureStatusEnum status) {
        this.status = status;
    }

    public static ProfilePictureStatus create(String input) throws DomainException {
        if (input == null || input.isBlank()) {
            throw new DomainException(
                "This is not a valid Status. Please, try again with a valid Profile Status.",
                ProfilePictureStatus.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        try {
            ProfilePictureStatusEnum status =
                ProfilePictureStatusEnum.valueOf(input.trim().toUpperCase(Locale.ROOT));
            return new ProfilePictureStatus(status);
        } catch (IllegalArgumentException e) {
            throw new DomainException(
                "This is not a valid Status. Please, try again with a valid Profile Status.",
                ProfilePictureStatus.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INVALID_ARGUMENT
            );
        }
    }

    public String value() {
        return this.status.toString().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ProfilePictureStatus pictureStatus))
            return false;
        return this.status.equals(pictureStatus.status);
    }

    @Override
    public int hashCode() {
        return this.status.hashCode();
    }
}
