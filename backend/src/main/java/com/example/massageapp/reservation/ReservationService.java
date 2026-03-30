package com.example.massageapp.reservation;

import com.example.massageapp.audit.AuditService;
import com.example.massageapp.availability.AvailabilityService;
import com.example.massageapp.common.BusinessRuleException;
import com.example.massageapp.common.ResourceNotFoundException;
import com.example.massageapp.reservation.dto.ReservationRequest;
import com.example.massageapp.reservation.dto.ReservationResponse;
import com.example.massageapp.security.AppUserPrincipal;
import com.example.massageapp.therapist.TherapistProfile;
import com.example.massageapp.user.Role;
import com.example.massageapp.user.User;
import com.example.massageapp.user.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final MassageServiceRepository massageServiceRepository;
    private final UserRepository userRepository;
    private final AvailabilityService availabilityService;
    private final ReservationStatusHistoryRepository historyRepository;
    private final ReservationMapper reservationMapper;
    private final AuditService auditService;

    public ReservationService(ReservationRepository reservationRepository,
                              MassageServiceRepository massageServiceRepository,
                              UserRepository userRepository,
                              AvailabilityService availabilityService,
                              ReservationStatusHistoryRepository historyRepository,
                              ReservationMapper reservationMapper,
                              AuditService auditService) {
        this.reservationRepository = reservationRepository;
        this.massageServiceRepository = massageServiceRepository;
        this.userRepository = userRepository;
        this.availabilityService = availabilityService;
        this.historyRepository = historyRepository;
        this.reservationMapper = reservationMapper;
        this.auditService = auditService;
    }

    @PreAuthorize("hasAnyRole('CLIENT','FRONT_COUNTER')")
    @Transactional
    public ReservationResponse createReservation(AppUserPrincipal actor, ReservationRequest request) {
        User client = loadClient(actor, request.clientId());
        MassageService service = massageServiceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        LocalDateTime end = request.reservationStart().plusMinutes(service.getDurationMinutes());
        TherapistProfile therapist = availabilityService.pickTherapist(request.reservationStart(), end, request.preferredTherapistGender());
        if (therapist == null) {
            throw new BusinessRuleException("No therapist available for the selected slot");
        }

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setService(service);
        reservation.setAssignedTherapist(therapist);
        reservation.setCreatedByUser(userRepository.findById(actor.id()).orElseThrow());
        reservation.setCreatedByRole(actor.role() == Role.CLIENT ? CreationSource.CLIENT : CreationSource.FRONT_COUNTER);
        reservation.setReservationStart(request.reservationStart());
        reservation.setReservationEnd(end);
        reservation.setNotes(request.notes());
        reservationRepository.save(reservation);
        writeHistory(reservation, null, ReservationStatus.CONFIRMED, actor.fullName(), "Reservation created");
        auditService.log(actor.fullName(), "CREATE_RESERVATION", "RESERVATION", String.valueOf(reservation.getId()), null, "Therapist auto-assigned");
        return reservationMapper.toResponse(reservation);
    }

    @PreAuthorize("hasAnyRole('CLIENT','FRONT_COUNTER')")
    @Transactional
    public ReservationResponse modifyReservation(AppUserPrincipal actor, Long reservationId, ReservationRequest request) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (ChronoUnit.DAYS.between(LocalDateTime.now(), reservation.getReservationStart()) < 2) {
            throw new BusinessRuleException("Reservation can only be modified at least 2 days before the reservation date");
        }
        if (actor.role() == Role.CLIENT && !reservation.getClient().getId().equals(actor.id())) {
            throw new BusinessRuleException("Clients can only modify their own reservations");
        }
        MassageService service = massageServiceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        LocalDateTime end = request.reservationStart().plusMinutes(service.getDurationMinutes());
        TherapistProfile therapist = availabilityService.pickTherapist(request.reservationStart(), end, request.preferredTherapistGender());
        if (therapist == null) {
            throw new BusinessRuleException("No therapist available for the selected slot");
        }
        reservation.setService(service);
        reservation.setReservationStart(request.reservationStart());
        reservation.setReservationEnd(end);
        reservation.setAssignedTherapist(therapist);
        reservation.setNotes(request.notes());
        auditService.log(actor.fullName(), "MODIFY_RESERVATION", "RESERVATION", String.valueOf(reservation.getId()), null, "Reservation updated with new slot");
        return reservationMapper.toResponse(reservation);
    }

    @PreAuthorize("hasAnyRole('CLIENT','FRONT_COUNTER')")
    @Transactional
    public void cancelReservation(AppUserPrincipal actor, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (actor.role() == Role.CLIENT && !reservation.getClient().getId().equals(actor.id())) {
            throw new BusinessRuleException("Clients can only cancel their own reservations");
        }
        ReservationStatus previous = reservation.getStatus();
        reservation.setStatus(ReservationStatus.CANCELLED);
        writeHistory(reservation, previous, ReservationStatus.CANCELLED, actor.fullName(), "Reservation cancelled");
        auditService.log(actor.fullName(), "CANCEL_RESERVATION", "RESERVATION", String.valueOf(reservationId), null, "Reservation cancelled");
    }

    @PreAuthorize("hasAnyRole('CLIENT','FRONT_COUNTER','THERAPIST','MANAGER_ADMIN')")
    public List<ReservationResponse> listReservations(AppUserPrincipal actor) {
        List<Reservation> reservations = switch (actor.role()) {
            case CLIENT -> reservationRepository.findByClientId(actor.id());
            case THERAPIST -> reservationRepository.findByAssignedTherapistId(actor.id());
            default -> reservationRepository.findAll();
        };
        return reservations.stream().map(reservationMapper::toResponse).toList();
    }

    public Reservation findById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Transactional
    public void markNoShowAndCharge(Reservation reservation) {
        ReservationStatus previous = reservation.getStatus();
        reservation.setStatus(ReservationStatus.NO_SHOW);
        reservation.setAttendanceStatus(AttendanceStatus.NO_SHOW);
        reservation.setPaymentStatus(PaymentStatus.NO_SHOW_CHARGED);
        reservation.setNoShowCharged(true);
        writeHistory(reservation, previous, ReservationStatus.NO_SHOW, "scheduler", "No-show auto-charge applied");
    }

    private User loadClient(AppUserPrincipal actor, Long clientId) {
        if (actor.role() == Role.CLIENT && !actor.id().equals(clientId)) {
            throw new BusinessRuleException("Clients can only create reservations for themselves");
        }
        User client = userRepository.findById(clientId).orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        if (client.getRole() != Role.CLIENT) {
            throw new BusinessRuleException("Reservation target must be a client");
        }
        return client;
    }

    private void writeHistory(Reservation reservation, ReservationStatus from, ReservationStatus to, String actor, String note) {
        ReservationStatusHistory history = new ReservationStatusHistory();
        history.setReservation(reservation);
        history.setFromStatus(from == null ? to : from);
        history.setToStatus(to);
        history.setActor(actor);
        history.setNote(note);
        historyRepository.save(history);
    }
}
