package com.example.massageapp.request.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record BlockTimeRequestDto(@NotNull @Future LocalDateTime startTime, @NotNull @Future LocalDateTime endTime, @NotBlank String reason) {
}
