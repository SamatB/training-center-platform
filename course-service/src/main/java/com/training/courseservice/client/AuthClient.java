package com.training.courseservice.client;

import com.training.courseservice.dto.response.AuthUserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/api/auth/internal/users/{id}")
    AuthUserResponse getUserById(@PathVariable UUID id);
}
