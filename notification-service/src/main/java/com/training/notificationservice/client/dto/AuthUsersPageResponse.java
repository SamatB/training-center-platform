package com.training.notificationservice.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthUsersPageResponse(
        List<AuthUserResponse> content,
        int totalPages
) {
}