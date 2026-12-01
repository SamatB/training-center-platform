package com.training.notificationservice.client;

import com.training.notificationservice.client.dto.AuthUsersPageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.training.notificationservice.client.dto.AdminNotificationRecipientResponse;
import java.util.List;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/api/auth/admin/users")
    AuthUsersPageResponse getUsersByRole(
            @RequestParam("role") String role,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );
    @GetMapping("/api/internal/admin/notification-recipients")
    List<AdminNotificationRecipientResponse> getAdminRecipients();
}