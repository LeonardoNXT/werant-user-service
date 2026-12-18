package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.domain.enums.ImageTypesEnum;
import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;
import dev.foundation.userservice.errors.types.ViolationEnum;

import java.util.Locale;

public class ProfilePictureType {
    private final ImageTypesEnum profilePictureType;

    private ProfilePictureType(ImageTypesEnum imageTypesEnum) {
        this.profilePictureType = imageTypesEnum;
    }

    public static ProfilePictureType create(String imageType) throws DomainException {
        if (imageType == null || imageType.isBlank()) {
            throw new DomainException(
                "This image type is not accepted. Please, try a new one.",
                ProfilePictureType.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INVALID_ARGUMENT
            );
        }

        try {
            ImageTypesEnum type = ImageTypesEnum.valueOf(imageType.trim().toUpperCase(Locale.ROOT));
            return new ProfilePictureType(type);
        } catch (IllegalArgumentException e) {
            throw new DomainException(
                "This image type is not accepted. Please, try a new one.",
                ProfilePictureType.class.getSimpleName(),
                OriginResolver.currentMethod(),
                ViolationEnum.INVALID_ARGUMENT
            );
        }
    }

    public String value() {
        return this.profilePictureType.toString().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ProfilePictureType pictureType))
            return false;
        return this.profilePictureType.equals(pictureType.profilePictureType);
    }

    @Override
    public int hashCode() {
        return this.profilePictureType.hashCode();
    }
}
