package com.training.authservice.kafka;

import com.training.authservice.event.UserDeletedEvent;
import com.training.authservice.event.UserProfileUpdatedEvent;
import com.training.authservice.event.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.user-registered}")
    private String userRegisteredTopic;

    @Value("${app.kafka.topics.user-profile-updated}")
    private String userProfileUpdatedTopic;

    @Value("${app.kafka.topics.user-deleted}")
    private String userDeletedTopic;

    public void sendUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Отправка UserRegisteredEvent для userId={}", event.userId());

        kafkaTemplate
                .send(userRegisteredTopic, event.userId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info(
                                "Успешно отправлено в topic={}, partition={}, offset={}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset()
                        );
                    } else {
                        log.error("Ошибка отправки UserRegisteredEvent для userId={}", event.userId(), ex);
                    }
                });
    }

    public void sendUserProfileUpdatedEvent(UserProfileUpdatedEvent event) {
        log.info("Отправка UserProfileUpdatedEvent для userId={}", event.userId());

        kafkaTemplate
                .send(userProfileUpdatedTopic, event.userId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("UserProfileUpdatedEvent успешно отправлено, userId={}", event.userId());
                    } else {
                        log.error("Ошибка отправки UserProfileUpdatedEvent, userId={}", event.userId(), ex);
                    }
                });
    }

    public void sendUserDeletedEvent(UserDeletedEvent event) {
        log.info("Отправка UserDeletedEvent для userId={}", event.userId());

        kafkaTemplate.send(userDeletedTopic, event.userId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("UserDeletedEvent успешно отправлено, userId={}", event.userId());
                    } else {
                        log.error("Ошибка отправки UserDeletedEvent, userId={}", event.userId(), ex);
                    }
                });
    }
}