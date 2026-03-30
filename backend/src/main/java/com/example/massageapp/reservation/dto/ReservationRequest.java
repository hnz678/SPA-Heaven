package com.example.massageapp.reservation.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull Long clientId,
        @NotNull Long serviceId,
        @NotNull @Future LocalDateTime reservationStart,
        String notes,
        String preferredTherapistGender
) {
}
