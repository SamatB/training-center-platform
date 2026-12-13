package com.training.userservice.event;

import java.util.UUID;

public record UserDeletedEvent(
        UUID userId
) {
}