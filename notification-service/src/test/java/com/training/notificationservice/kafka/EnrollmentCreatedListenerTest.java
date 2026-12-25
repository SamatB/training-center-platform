package com.training.notificationservice.kafka;

import com.training.notificationservice.client.AuthClient;
import com.training.notificationservice.client.CourseClient;
import com.training.notificationservice.client.UserClient;
import com.training.notificationservice.client.dto.AdminNotificationRecipientResponse;
import com.training.notificationservice.client.dto.CourseResponse;
import com.training.notificationservice.client.dto.UserResponse;
import com.training.notificationservice.event.EnrollmentCreatedEvent;
import com.training.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;


import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)

class EnrollmentCreatedListenerTest {



    @Mock
    private UserClient userClient;

    @Mock
    private CourseClient courseClient;

    @Mock
    private AuthClient authClient;

    @Mock
   private NotificationService notificationService;

    @InjectMocks
    private EnrollmentCreatedListener listener;

    @Test
    void shouldSendEnrollmentNotifications() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();

        EnrollmentCreatedEvent event = new EnrollmentCreatedEvent(
                UUID.randomUUID(),
                studentId,
                courseId);

        UserResponse student = new UserResponse(studentId, "Иван", "Иванов", "student@test.com", null, null);

        CourseResponse course = new CourseResponse(courseId, "Java", "Описание", teacherId, 10, null, true, null, null);

        UserResponse teacher = new UserResponse(teacherId, "Петр", "Петров", "teacher@test.com", null, null);

        UserResponse admin = new UserResponse(adminId, "Админ", "Админов", "admin@test.com", null, null);

        AdminNotificationRecipientResponse activeAdmin = new AdminNotificationRecipientResponse(adminId, "Админ", "Админов", "admin@test.com", true);

        when(userClient.getUserById(studentId)).thenReturn(student);
        when(courseClient.getCourseById(courseId)).thenReturn(course);
        when(userClient.getUserById(teacherId)).thenReturn(teacher);
        when(authClient.getAdminRecipients()).thenReturn(List.of(activeAdmin));
        when(userClient.getUserById(adminId)).thenReturn(admin);

        listener.handle(event);

        verify(notificationService).sendEmail(eq("student@test.com"), anyString(), anyString());
        verify(notificationService).sendEmail(eq("teacher@test.com"), anyString(), anyString());
        verify(notificationService).sendEmail(eq("admin@test.com"), anyString(), anyString());


    }
    }