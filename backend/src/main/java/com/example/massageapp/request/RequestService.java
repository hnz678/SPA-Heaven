package com.example.massageapp.request;

import com.example.massageapp.audit.AuditService;
import com.example.massageapp.common.BusinessRuleException;
import com.example.massageapp.common.ResourceNotFoundException;
import com.example.massageapp.request.dto.BlockTimeRequestDto;
import com.example.massageapp.request.dto.ReassignmentRequestDto;
import com.example.massageapp.reservation.Reservation;
import com.example.massageapp.reservation.ReservationService;
import com.example.massageapp.security.AppUserPrincipal;
import com.example.massageapp.therapist.TherapistProfile;
import com.example.massageapp.therapist.TherapistProfileRepository;
import com.example.massageapp.user.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestService {
    private final ReassignmentRequestRepository reassignmentRequestRepository;
    private final TherapistBlockRequestRepository blockRequestRepository;
    private final ReservationService reservationService;
    private final TherapistProfileRepository therapistProfileRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public RequestService(ReassignmentRequestRepository reassignmentRequestRepository,
                          TherapistBlockRequestRepository blockRequestRepository,
                          ReservationService reservationService,
                          TherapistProfileRepository therapistProfileRepository,
                          UserRepository userRepository,
                          AuditService auditService) {
        this.reassignmentRequestRepository = reassignmentRequestRepository;
        this.blockRequestRepository = blockRequestRepository;
        this.reservationService = reservationService;
        this.therapistProfileRepository = therapistProfileRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @PreAuthorize("hasRole('FRONT_COUNTER')")
    @Transactional
    public ReassignmentRequest submitReassignment(AppUserPrincipal principal, ReassignmentRequestDto dto) {
        Reservation reservation = reservationService.findById(dto.reservationId());
        ReassignmentRequest request = new ReassignmentRequest();
        request.setReservation(reservation);
        request.setRequestedBy(userRepository.findById(principal.id()).orElseThrow());
        request.setCurrentTherapist(reservation.getAssignedTherapist());
        if (dto.requestedTherapistId() != null) {
            TherapistProfile requested = therapistProfileRepository.findById(dto.requestedTherapistId())
                    .orElseThrow(() -> new ResourceNotFoundException("Requested therapist not found"));
            request.setRequestedTherapist(requested);
        }
        request.setReason(dto.reason());
        reassignmentRequestRepository.save(request);
        auditService.log(principal.fullName(), "REQUEST_REASSIGNMENT", "REASSIGNMENT_REQUEST", String.valueOf(request.getId()), dto.reason(), "Front counter submitted request");
        return request;
    }

    @PreAuthorize("hasRole('THERAPIST')")
    @Transactional
    public TherapistBlockRequest submitBlockRequest(AppUserPrincipal principal, BlockTimeRequestDto dto) {
        if (!dto.endTime().isAfter(dto.startTime())) {
            throw new BusinessRuleException("End time must be after start time");
        }
        TherapistProfile therapist = therapistProfileRepository.findById(principal.id())
                .orElseThrow(() -> new ResourceNotFoundException("Therapist not found"));
        TherapistBlockRequest request = new TherapistBlockRequest();
        request.setTherapist(therapist);
        request.setRequestedBy(userRepository.findById(principal.id()).orElseThrow());
        request.setStartTime(dto.startTime());
        request.setEndTime(dto.endTime());
        request.setReason(dto.reason());
        blockRequestRepository.save(request);
        auditService.log(principal.fullName(), "REQUEST_BLOCK_TIME", "BLOCK_REQUEST", String.valueOf(request.getId()), dto.reason(), "Therapist submitted block request");
        return request;
    }

    @PreAuthorize("hasAnyRole('THERAPIST','MANAGER_ADMIN')")
    public List<TherapistBlockRequest> listBlockRequests(AppUserPrincipal principal) {
        return principal.role().name().equals("THERAPIST")
                ? blockRequestRepository.findByTherapistId(principal.id())
                : blockRequestRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('FRONT_COUNTER','MANAGER_ADMIN')")
    public List<ReassignmentRequest> listReassignmentRequests() {
        return reassignmentRequestRepository.findAll();
    }
}
