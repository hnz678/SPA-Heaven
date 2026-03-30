package com.example.massageapp.reservation;

import com.example.massageapp.reservation.dto.ReservationResponse;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {
    public ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getClient().getFullName(),
                reservation.getService().getName(),
                reservation.getAssignedTherapist().getUser().getFullName(),
                reservation.getReservationStart(),
                reservation.getReservationEnd(),
                reservation.getStatus(),
                reservation.getPaymentStatus(),
                reservation.getAttendanceStatus(),
                reservation.getNotes()
        );
    }
}
