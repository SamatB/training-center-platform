package com.training.courseservice.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignTeacherRequest(
        @NotNull(message = "Идентификатор преподавателя обязателен")
        UUID teacherId
) {
}
