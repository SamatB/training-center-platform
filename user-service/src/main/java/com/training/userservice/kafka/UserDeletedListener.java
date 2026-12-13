package com.training.userservice.kafka;

import com.training.userservice.event.UserDeletedEvent;
import com.training.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserDeletedListener {

    private final UserRepository userRepository;

    @KafkaListener(
            topics = "${app.kafka.topics.user-deleted}",
            groupId = "user-service",
            properties = {
                    "spring.json.value.default.type=com.training.userservice.event.UserDeletedEvent"
            }
    )
    public void handleUserDeleted(UserDeletedEvent event) {
        log.info("Получено UserDeletedEvent для пользователя id: {}", event.userId());

        if (!userRepository.existsById(event.userId())) {
            log.warn("Профиль пользователя с id {} уже отсутствует", event.userId());
            return;
        }

        userRepository.deleteById(event.userId());
        log.info("Профиль пользователя успешно удалён, id: {}", event.userId());
    }
}
