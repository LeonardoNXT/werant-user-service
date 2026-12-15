package dev.foundation.userservice.domain.value_objects;

import dev.foundation.userservice.errors.DomainException;
import dev.foundation.userservice.errors.helpers.OriginResolver;

public class UserVersion {
    private final Integer version;

    private UserVersion(Integer version) {
        this.version = version;
    }

    public static UserVersion create(int version) throws DomainException {

        if (version < 0) {
            throw new DomainException(
                "Version cannot be < 0",
                UserVersion.class.getSimpleName(),
                OriginResolver.currentMethod()
            );
        }

        return new UserVersion(version);
    }

    public Integer value() {
        return this.version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof UserVersion userVersionVo))
            return false;
        return this.version.equals(userVersionVo.value());
    }

    @Override
    public int hashCode() {
        return this.version.hashCode();
    }
}
