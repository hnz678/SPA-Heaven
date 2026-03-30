package com.example.massageapp.reservation;

import com.example.massageapp.reservation.dto.ReservationRequest;
import com.example.massageapp.reservation.dto.ReservationResponse;
import com.example.massageapp.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponse> list(@AuthenticationPrincipal AppUserPrincipal principal) {
        return reservationService.listReservations(principal);
    }

    @PostMapping
    public ReservationResponse create(@AuthenticationPrincipal AppUserPrincipal principal,
                                      @Valid @RequestBody ReservationRequest request) {
        return reservationService.createReservation(principal, request);
    }

    @PutMapping("/{id}")
    public ReservationResponse update(@AuthenticationPrincipal AppUserPrincipal principal,
                                      @PathVariable Long id,
                                      @Valid @RequestBody ReservationRequest request) {
        return reservationService.modifyReservation(principal, id, request);
    }

    @DeleteMapping("/{id}")
    public void cancel(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long id) {
        reservationService.cancelReservation(principal, id);
    }
}
