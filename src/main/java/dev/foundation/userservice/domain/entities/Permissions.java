package dev.foundation.userservice.domain.entities;

import dev.foundation.userservice.domain.aggregate.AggregateRoot;
import dev.foundation.userservice.domain.value_objects.Date;
import dev.foundation.userservice.domain.value_objects.WRN;

import java.util.UUID;

public class Permissions extends AggregateRoot {
    private final UUID id;
    private final String name;
    private final String description;
    private final WRN wrn;
    private final String status;
    private final Date deprecatedAt;
    private final Date deactivatedAt;
    private final Date createdAt;
    private final Date updatedAt;
}
