package com.example.massageapp.request;

import com.example.massageapp.audit.AuditService;
import com.example.massageapp.audit.EmailService;
import com.example.massageapp.common.ResourceNotFoundException;
import com.example.massageapp.request.dto.ApprovalDecisionDto;
import com.example.massageapp.reservation.Reservation;
import com.example.massageapp.security.AppUserPrincipal;
import com.example.massageapp.therapist.TherapistBlockTime;
import com.example.massageapp.therapist.TherapistBlockTimeRepository;
import com.example.massageapp.user.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ManagerApprovalService {
    private final ReassignmentRequestRepository reassignmentRequestRepository;
    private final TherapistBlockRequestRepository blockRequestRepository;
    private final TherapistBlockTimeRepository blockTimeRepository;
    private final AuditService auditService;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public ManagerApprovalService(ReassignmentRequestRepository reassignmentRequestRepository,
                                  TherapistBlockRequestRepository blockRequestRepository,
                                  TherapistBlockTimeRepository blockTimeRepository,
                                  AuditService auditService,
                                  EmailService emailService,
                                  UserRepository userRepository) {
        this.reassignmentRequestRepository = reassignmentRequestRepository;
        this.blockRequestRepository = blockRequestRepository;
        this.blockTimeRepository = blockTimeRepository;
        this.auditService = auditService;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('MANAGER_ADMIN')")
    @Transactional
    public ReassignmentRequest reviewReassignment(AppUserPrincipal principal, Long requestId, ApprovalDecisionDto dto) {
        ReassignmentRequest request = reassignmentRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Reassignment request not found"));
        request.setStatus(dto.approved() ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        request.setReviewNote(dto.note());
        request.setReviewedAt(Instant.now());
        request.setReviewedBy(userRepository.findById(principal.id()).orElseThrow());

        if (dto.approved() && request.getRequestedTherapist() != null) {
            Reservation reservation = request.getReservation();
            reservation.setAssignedTherapist(request.getRequestedTherapist());
            emailService.sendBossNotification(
                    "Therapist reassignment approved",
                    "Reservation %d reassigned from %s to %s. Reason: %s. Approved by %s.".formatted(
                            reservation.getId(),
                            request.getCurrentTherapist().getUser().getFullName(),
                            request.getRequestedTherapist().getUser().getFullName(),
                            request.getReason(),
                            principal.fullName())
            );
        }
        auditService.log(principal.fullName(), dto.approved() ? "APPROVE_REASSIGNMENT" : "REJECT_REASSIGNMENT",
                "REASSIGNMENT_REQUEST", String.valueOf(requestId), dto.note(), request.getReason());
        return request;
    }

    @PreAuthorize("hasRole('MANAGER_ADMIN')")
    @Transactional
    public TherapistBlockRequest reviewBlockRequest(AppUserPrincipal principal, Long requestId, ApprovalDecisionDto dto) {
        TherapistBlockRequest request = blockRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Block request not found"));
        request.setStatus(dto.approved() ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        request.setReviewNote(dto.note());
        request.setReviewedAt(Instant.now());
        request.setReviewedBy(userRepository.findById(principal.id()).orElseThrow());
        if (dto.approved()) {
            TherapistBlockTime blockTime = new TherapistBlockTime();
            blockTime.setTherapist(request.getTherapist());
            blockTime.setSourceRequest(request);
            blockTime.setStartTime(request.getStartTime());
            blockTime.setEndTime(request.getEndTime());
            blockTimeRepository.save(blockTime);
        }
        auditService.log(principal.fullName(), dto.approved() ? "APPROVE_BLOCK" : "REJECT_BLOCK",
                "THERAPIST_BLOCK_REQUEST", String.valueOf(requestId), dto.note(), request.getReason());
        return request;
    }
}
