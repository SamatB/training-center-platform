package com.training.authservice.controller;

import com.training.authservice.dto.response.AdminNotificationRecipientResponse;
import com.training.authservice.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/internal/admin")
@RequiredArgsConstructor
public class InternalAdminNotificationController {

    private final AdminUserService adminUserService;

    @GetMapping("/notification-recipients")
    public List<AdminNotificationRecipientResponse> getAdminRecipients() {

        return adminUserService.getAdminRecipients();
    }
}
