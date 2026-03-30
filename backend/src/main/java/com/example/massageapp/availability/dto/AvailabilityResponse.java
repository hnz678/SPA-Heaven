package com.example.massageapp.availability.dto;

import java.time.LocalDateTime;

public record AvailabilityResponse(LocalDateTime slotStart, LocalDateTime slotEnd, Long therapistId, String therapistName) {
}
