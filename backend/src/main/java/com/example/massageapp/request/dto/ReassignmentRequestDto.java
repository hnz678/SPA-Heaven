package com.example.massageapp.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReassignmentRequestDto(@NotNull Long reservationId, Long requestedTherapistId, @NotBlank String reason) {
}
