package com.training.userservice.event;

import java.util.UUID;

public record UserProfileUpdatedEvent(
        UUID userId,
        String firstName,
        String lastName,
        String email
) {
}
