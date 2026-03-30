package com.example.massageapp.therapist;

import com.example.massageapp.reservation.ReservationService;
import com.example.massageapp.reservation.dto.ReservationResponse;
import com.example.massageapp.security.AppUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/therapist")
public class TherapistScheduleController {
    private final ReservationService reservationService;

    public TherapistScheduleController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/schedule")
    public List<ReservationResponse> getSchedule(@AuthenticationPrincipal AppUserPrincipal principal) {
        return reservationService.listReservations(principal);
    }
}
