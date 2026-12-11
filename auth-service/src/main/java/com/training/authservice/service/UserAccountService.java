package com.training.authservice.service;
import com.training.authservice.dto.request.RegisterRequest;
import com.training.authservice.dto.response.UserAccountResponse;
import com.training.authservice.entity.Role;
import com.training.authservice.entity.UserAccount;
import com.training.authservice.event.UserRegisteredEvent;
import com.training.authservice.exception.EntityAlreadyExistsException;
import com.training.authservice.kafka.UserEventProducer;
import com.training.authservice.mapper.UserAccountMapper;
import com.training.authservice.repository.UserAccountRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final UserAccountMapper userAccountMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserEventProducer userEventProducer;

    public UserAccountResponse register(RegisterRequest request) {

        if (userAccountRepository.existsByEmail(request.getEmail())) {
            throw new EntityAlreadyExistsException(
                    String.format("Пользователь с такой электронной почтой '%s' уже существует.", request.getEmail())
            );
        }

        UserAccount userAccount = userAccountMapper.toEntity(request);

        userAccount.setRole(Role.STUDENT);
        LocalDateTime now = LocalDateTime.now();
        userAccount.setCreatedAt(now);
        userAccount.setUpdatedAt(now);
        userAccount.setPassword(passwordEncoder.encode(request.getPassword()));

        userAccount.setEnabled(true);

        UserAccount savedUserAccount = userAccountRepository.save(userAccount);
        UserRegisteredEvent event = new UserRegisteredEvent(
                savedUserAccount.getId(),
                savedUserAccount.getFirstName(),
                savedUserAccount.getLastName(),
                savedUserAccount.getEmail());

        userEventProducer.sendUserRegisteredEvent(event);

        return userAccountMapper.toResponse(savedUserAccount);
    }

    @Transactional(readOnly = true)
    public UserAccountResponse getUserById(UUID userId) {

        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Пользователь с id " + userId + " не найден"
                ));

        log.info("Пользователь найден: {}", userAccount.getId());

        return userAccountMapper.toResponse(userAccount);
    }
}