package com.training.userservice.kafka;

import com.training.userservice.entity.User;
import com.training.userservice.event.UserProfileUpdatedEvent;
import com.training.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserProfileUpdatedListener {

    private final UserRepository userRepository;

    @KafkaListener(
            topics = "${app.kafka.topics.user-profile-updated}",
            groupId = "user-service",
            properties = {
                    "spring.json.value.default.type=com.training.userservice.event.UserProfileUpdatedEvent"
            }
    )
    public void handleUserProfileUpdated(UserProfileUpdatedEvent event) {
        log.info("Получено UserProfileUpdatedEvent для пользователя id: {}", event.userId());

        User user = userRepository.findById(event.userId()).orElse(null);

        if (user == null) {
            log.warn("Профиль пользователя с id {} не найден", event.userId());
            return;
        }

        log.info("Обновление профиля пользователя id: {}", event.userId());

        user.setFirstName(event.firstName());
        user.setLastName(event.lastName());
        user.setEmail(event.email());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        log.info("Профиль пользователя успешно обновлён, id: {}", event.userId());
    }
}