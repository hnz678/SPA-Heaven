package com.example.massageapp.reservation.dto;

import com.example.massageapp.reservation.AttendanceStatus;
import com.example.massageapp.reservation.PaymentStatus;
import com.example.massageapp.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        String clientName,
        String serviceName,
        String therapistName,
        LocalDateTime reservationStart,
        LocalDateTime reservationEnd,
        ReservationStatus status,
        PaymentStatus paymentStatus,
        AttendanceStatus attendanceStatus,
        String notes
) {
}
