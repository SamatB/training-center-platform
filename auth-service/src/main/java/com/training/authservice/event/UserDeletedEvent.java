package com.training.authservice.event;

import java.util.UUID;

public record UserDeletedEvent(
        UUID userId
) {
}
