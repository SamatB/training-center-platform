package com.training.notificationservice.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthUserResponse(
        UUID id,
        boolean enabled
) {}
