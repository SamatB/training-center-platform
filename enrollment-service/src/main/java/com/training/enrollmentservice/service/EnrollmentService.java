package com.training.enrollmentservice.service;

import com.training.enrollmentservice.client.CourseClient;
import com.training.enrollmentservice.client.UserClient;
import com.training.enrollmentservice.dto.request.EnrollmentRequest;
import com.training.enrollmentservice.dto.response.CourseResponse;
import com.training.enrollmentservice.dto.response.EnrollmentResponse;
import com.training.enrollmentservice.entity.Enrollment;
import com.training.enrollmentservice.event.EnrollmentCreatedEvent;
import com.training.enrollmentservice.exception.DownstreamServiceException;
import com.training.enrollmentservice.exception.EnrollmentAlreadyExistsException;
import com.training.enrollmentservice.exception.EnrollmentNotFoundException;
import com.training.enrollmentservice.kafka.EnrollmentEventProducer;
import com.training.enrollmentservice.mapper.EnrollmentMapper;
import com.training.enrollmentservice.repository.EnrollmentRepository;
import com.training.enrollmentservice.dto.response.UserResponse;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import feign.FeignException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentMapper enrollmentMapper;
    private final EnrollmentEventProducer enrollmentEventProducer;
    private final CourseClient courseClient;
    private final UserClient userClient;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            EnrollmentMapper enrollmentMapper,
            EnrollmentEventProducer enrollmentEventProducer,
            CourseClient courseClient, UserClient userClient) {

        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentMapper = enrollmentMapper;
        this.enrollmentEventProducer = enrollmentEventProducer;
        this.courseClient = courseClient;
        this.userClient = userClient;
    }

    public EnrollmentResponse createEnrollment(EnrollmentRequest request) {

        boolean alreadyExists =
                enrollmentRepository.existsByUserIdAndCourseId(
                        request.getUserId(),
                        request.getCourseId()
                );

        if (alreadyExists) {
            throw new EnrollmentAlreadyExistsException(
                    "Вы уже записаны на этот курс"
            );
        }
        log.info("Проверяем существование пользователя id={}", request.getUserId());
        try {
            userClient.getById(request.getUserId());
        } catch (FeignException ex) {
            throw new DownstreamServiceException(
                    "user-service",
                    ex.status(),
                    request.getUserId().toString(),
                    ex.status() == 404
                            ? "Пользователь не найден"
                            : (ex.status() < 0 || ex.status() >= 500)
                            ? "Сервис пользователей временно недоступен"
                            : "Ошибка при обращении к сервису пользователей",
                    ex
            );
        }

        log.info("Проверяем существование курса id={}", request.getCourseId());
        try {
            courseClient.getCourseById(request.getCourseId());
        } catch (FeignException ex) {
            throw new DownstreamServiceException(
                    "course-service",
                    ex.status(),
                    request.getCourseId().toString(),
                    ex.status() == 404
                            ? "Курс не найден"
                            : (ex.status() < 0 || ex.status() >= 500)
                            ? "Сервис курсов временно недоступен"
                            : "Ошибка при обращении к сервису курсов",
                    ex
            );
        }

        Enrollment enrollment = enrollmentMapper.toEntity(request);

        enrollment.setEnrollmentDate(LocalDateTime.now());
        enrollment.setCreatedAt(LocalDateTime.now());
        enrollment.setUpdatedAt(LocalDateTime.now());
        enrollment.setStatus("ACTIVE");

        Enrollment saved = enrollmentRepository.save(enrollment);

        EnrollmentCreatedEvent event = new EnrollmentCreatedEvent(
                saved.getId(),
                saved.getUserId(),
                saved.getCourseId()
        );

        enrollmentEventProducer.sendEnrollmentCreatedEvent(event);

        return enrollmentMapper.toResponse(saved);
    }

    public EnrollmentResponse getEnrollmentById(UUID id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new EnrollmentNotFoundException(
                                "Запись не найдена с id: " + id
                        ));

        return enrollmentMapper.toResponse(enrollment);
    }

    public CourseResponse getCourseById(UUID courseId) {
        log.info("Начинаем получение курса с id: {}", courseId);
        try {
            CourseResponse course = courseClient.getCourseById(courseId);
            log.info("Курс с id: {} успешно получен", courseId);

            return course;

        } catch (FeignException ex) {
            throw new DownstreamServiceException(
                    "course-service",
                    ex.status(),
                    courseId.toString(),
                    ex.status() == 404
                            ? "Курс не найден"
                            : (ex.status() < 0 || ex.status() >= 500)
                            ? "Сервис курсов временно недоступен"
                            : "Ошибка при обращении к сервису курсов",
                    ex
            );
        }
    }

    public UserResponse getUserById(UUID userId) {
        log.info("Начинаем получение пользователя с id={}", userId);

        try {
            UserResponse user = userClient.getById(userId);

            log.info("Пользователь с id={} успешно получен", userId);

            return user;
        } catch (FeignException ex) {
            throw new DownstreamServiceException(
                    "user-service",
                    ex.status(),
                    userId.toString(),
                    ex.status() == 404
                            ? "Пользователь не найден"
                            : (ex.status() < 0 || ex.status() >= 500)
                            ? "Сервис пользователей временно недоступен"
                            : "Ошибка при обращении к сервису пользователей",
                    ex
            );
        }
    }

    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }

    public List<EnrollmentResponse> getEnrollmentsByUserId(UUID userId) {
        return enrollmentRepository.findByUserId(userId)
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }

    public List<EnrollmentResponse> getEnrollmentsByCourseId(UUID courseId) {
        return enrollmentRepository.findByCourseId(courseId)
                .stream()
                .map(enrollmentMapper::toResponse)
                .toList();
    }

    public EnrollmentResponse updateEnrollment(
            UUID id,
            EnrollmentRequest request
    ) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new EnrollmentNotFoundException(
                                "Запись не найдена с id: " + id
                        ));

        enrollment.setUserId(request.getUserId());
        enrollment.setCourseId(request.getCourseId());
        enrollment.setUpdatedAt(LocalDateTime.now());

        Enrollment updated = enrollmentRepository.save(enrollment);

        return enrollmentMapper.toResponse(updated);
    }

    public void deleteEnrollment(UUID id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new EnrollmentNotFoundException(
                                "Запись не найдена с id: " + id
                        ));

        enrollmentRepository.deleteById(enrollment.getId());
    }
}