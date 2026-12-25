package com.training.notificationservice.kafka;

import com.training.notificationservice.client.AuthClient;
import com.training.notificationservice.client.CourseClient;
import com.training.notificationservice.client.UserClient;
import com.training.notificationservice.client.dto.AdminNotificationRecipientResponse;
import com.training.notificationservice.client.dto.CourseResponse;
import com.training.notificationservice.client.dto.UserResponse;
import com.training.notificationservice.event.EnrollmentCreatedEvent;
import com.training.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EnrollmentCreatedListener {

    private final UserClient userClient;
    private final CourseClient courseClient;
    private final AuthClient authClient;
    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${app.kafka.topics.enrollment-created}",
            groupId = "notification-service"
    )
    public void handle(EnrollmentCreatedEvent event) {

        log.info("Получено EnrollmentCreatedEvent: enrollmentId={}, userId={}, courseId={}",
                event.enrollmentId(), event.userId(), event.courseId());

        log.info("Получение студента id: {} из user-service", event.userId());
        UserResponse student = userClient.getUserById(event.userId());

        log.info("Получение курса id: {} из course-service", event.courseId());
        CourseResponse course = courseClient.getCourseById(event.courseId());

        notifyStudent(student, course);
        notifyTeacher(student, course);
        notifyAdmins(event, student, course);
    }

    private void notifyStudent(UserResponse student, CourseResponse course) {
        String subject = "Вы записаны на курс";
        String message = """
                Здравствуйте, %s!
                Вы успешно записаны на курс "%s".
                """.formatted(student.firstName(), course.title());

        notificationService.sendEmail(student.email(), subject, message);
        log.info("Уведомление студенту id: {} успешно отправлено", student.id());
    }

    private void notifyTeacher(UserResponse student, CourseResponse course) {
        if (course.teacherId() == null) {
            log.warn("Для курса id: {} преподаватель не назначен", course.id());
            return;
        }

        log.info("Получение преподавателя id: {} из user-service", course.teacherId());
        UserResponse teacher = userClient.getUserById(course.teacherId());

        String subject = "Новый студент записался на курс";
        String message = """
                Здравствуйте, %s!
                На курс "%s" записался новый студент.
                Студент: %s %s
                """.formatted(teacher.firstName(), course.title(), student.firstName(), student.lastName());

        notificationService.sendEmail(teacher.email(), subject, message);
        log.info("Уведомление преподавателю id: {} успешно отправлено", teacher.id());
    }

    private void notifyAdmins(
            EnrollmentCreatedEvent event,
            UserResponse student,
            CourseResponse course
    ) {
        log.info("Получение пользователей с ролью ADMIN из auth-service");
        List<AdminNotificationRecipientResponse> admins = authClient.getAdminRecipients();

        List<AdminNotificationRecipientResponse> activeAdmins = admins.stream()
                .filter(AdminNotificationRecipientResponse::enabled)
                .toList();

        if (activeAdmins.isEmpty()) {
            log.warn("Активные администраторы не найдены");
            return;
        }

        log.info("Найдено активных администраторов: {}", activeAdmins.size());

        String subject = "Новая запись на курс";
        String message = """
                В Training Center Platform создана новая запись на курс.
                Студент: %s %s
                Курс: %s
                Enrollment ID: %s
                """.formatted(student.firstName(), student.lastName(), course.title(), event.enrollmentId());

        for (AdminNotificationRecipientResponse admin : activeAdmins) {
            log.info("Получение профиля администратора id: {} из user-service", admin.id());
            UserResponse adminProfile = userClient.getUserById(admin.id());

            notificationService.sendEmail(adminProfile.email(), subject, message);
            log.info("Уведомление администратору id: {} успешно отправлено", admin.id());
        }
    }
}