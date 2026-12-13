package com.training.authservice.kafka;

import com.training.authservice.event.UserDeletedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserEventProducerTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    private UserEventProducer producer;

    @BeforeEach
    void setUp() {
        producer = new UserEventProducer(kafkaTemplate);
        // Внедряем название топика, так как @Value не работает в обычном тесте
        ReflectionTestUtils.setField(producer, "userDeletedTopic", "user.deleted");
    }

    @Test
    void shouldSendUserDeletedEventToKafka() {
        // 1. Подготовка
        UUID userId = UUID.randomUUID();
        UserDeletedEvent event = new UserDeletedEvent(userId);

        // ВАЖНО: мок должен возвращать CompletableFuture, чтобы код не падал на .whenComplete()
        CompletableFuture<SendResult<String, Object>> future = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(future);

        // 2. Действие
        producer.sendUserDeletedEvent(event);

        // 3. Проверка
        verify(kafkaTemplate).send(eq("user.deleted"), eq(userId.toString()), eq(event));
    }
}
