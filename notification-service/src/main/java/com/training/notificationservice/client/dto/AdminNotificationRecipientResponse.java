package com.training.notificationservice.client.dto;

import java.util.UUID;

public record AdminNotificationRecipientResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        boolean enabled
) {}
