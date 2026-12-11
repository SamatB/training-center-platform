package com.training.authservice.controller;

import com.training.authservice.dto.response.UserAccountResponse;
import com.training.authservice.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth/internal/users")
@RequiredArgsConstructor
@Slf4j
public class InternalUserController {

    private final UserAccountService userAccountService;

    @GetMapping("/{id}")
    public UserAccountResponse getInternalUserById(@PathVariable UUID id) {

        log.info("Получен запрос на получение пользователя id: {}", id);
        return userAccountService.getUserById(id);
    }
}
