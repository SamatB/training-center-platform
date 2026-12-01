package com.training.notificationservice.kafka;

import com.training.notificationservice.client.AuthClient;
import com.training.notificationservice.client.dto.AdminNotificationRecipientResponse;
import com.training.notificationservice.dto.NotificationCreateRequest;
import com.training.notificationservice.entity.NotificationType;
import com.training.notificationservice.event.UserRegisteredEvent;
import com.training.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegisteredListener {

    private final AuthClient authClient;
    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${app.kafka.topics.user-registered}",
            groupId = "notification-service-user-registered",
            properties = {
                    "spring.json.value.default.type=com.training.notificationservice.event.UserRegisteredEvent"
            }
    )
    @Transactional
    public void handle(UserRegisteredEvent event) {

        log.info("Получено событие регистрации: userId={}", event.userId());

        // 1. Отправляем приветственное письмо новому пользователю
        String welcomeSubject = "Добро пожаловать в Training Center Platform";

        String welcomeMessage = """
                Здравствуйте, %s!
                Вы успешно зарегистрировались в Training Center Platform.
                Желаем успешного обучения!
                """.formatted(event.firstName());

        notificationService.create(new NotificationCreateRequest(
                event.userId(),
                event.email(),
                welcomeSubject,
                welcomeMessage,
                NotificationType.REGISTRATION
        ));

        notificationService.sendEmail(
                event.email(),
                welcomeSubject,
                welcomeMessage
        );

        log.info("Приветственное письмо отправлено: userId={}", event.userId());

        // 2. Получаем администраторов из auth-service через OpenFeign
        log.info("Запрос списка администраторов из auth-service");

        List<AdminNotificationRecipientResponse> admins =
                authClient.getAdminRecipients();

        log.info("Получено администраторов: {}", admins.size());

        // 3. Считаем активных администраторов
        long activeAdminsCount = admins.stream()
                .filter(AdminNotificationRecipientResponse::enabled)
                .count();

        if (activeAdminsCount == 0) {
            log.warn("Активные администраторы не найдены");
            return;
        }

        log.info("Найдено активных администраторов: {}", activeAdminsCount);

        // 4. Отправляем письмо каждому активному администратору
        String adminSubject = "Новая регистрация в Training Center Platform";

        String adminMessage = """
                Здравствуйте!
                В Training Center Platform зарегистрирован новый пользователь.

                Имя: %s
                Фамилия: %s
                Email: %s
                """.formatted(
                event.firstName(),
                event.lastName(),
                event.email()
        );

        for (AdminNotificationRecipientResponse admin : admins) {

            if (!admin.enabled()) {
                log.info(
                        "Администратор отключён, пропускаем: adminId={}",
                        admin.id()
                );
                continue;
            }

            log.info(
                    "Отправка письма администратору: adminId={}, email={}",
                    admin.id(),
                    admin.email()
            );

            notificationService.sendEmail(
                    admin.email(),
                    adminSubject,
                    adminMessage
            );

            log.info(
                    "Письмо администратору отправлено: adminId={}",
                    admin.id()
            );
        }
    }
}