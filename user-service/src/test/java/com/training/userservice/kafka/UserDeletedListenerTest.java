package com.training.userservice.kafka;

import com.training.userservice.event.UserDeletedEvent;
import com.training.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDeletedListenerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDeletedListener listener;

    @Test
    void shouldDeleteUserWhenExists() {
        UUID userId = UUID.randomUUID();
        UserDeletedEvent event = new UserDeletedEvent(userId);
        when(userRepository.existsById(userId)).thenReturn(true);

        listener.handleUserDeleted(event);

        verify(userRepository, times(1)).deleteById(userId);
    }

    @Test
    void shouldNotDeleteUserWhenNotExists() {
        UUID userId = UUID.randomUUID();
        UserDeletedEvent event = new UserDeletedEvent(userId);
        when(userRepository.existsById(userId)).thenReturn(false);

        listener.handleUserDeleted(event);

        verify(userRepository, never()).deleteById(userId);
    }
}