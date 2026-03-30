package com.example.massageapp.request;

import com.example.massageapp.reservation.Reservation;
import com.example.massageapp.therapist.TherapistProfile;
import com.example.massageapp.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "reassignment_requests")
public class ReassignmentRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "requested_by_user_id")
    private User requestedBy;

    @ManyToOne(optional = false)
    @JoinColumn(name = "current_therapist_id")
    private TherapistProfile currentTherapist;

    @ManyToOne
    @JoinColumn(name = "requested_therapist_id")
    private TherapistProfile requestedTherapist;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus status = ApprovalStatus.PENDING;

    @ManyToOne
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @Column(length = 500)
    private String reviewNote;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column
    private Instant reviewedAt;

    public Long getId() { return id; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public User getRequestedBy() { return requestedBy; }
    public void setRequestedBy(User requestedBy) { this.requestedBy = requestedBy; }
    public TherapistProfile getCurrentTherapist() { return currentTherapist; }
    public void setCurrentTherapist(TherapistProfile currentTherapist) { this.currentTherapist = currentTherapist; }
    public TherapistProfile getRequestedTherapist() { return requestedTherapist; }
    public void setRequestedTherapist(TherapistProfile requestedTherapist) { this.requestedTherapist = requestedTherapist; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public ApprovalStatus getStatus() { return status; }
    public void setStatus(ApprovalStatus status) { this.status = status; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
    public String getReviewNote() { return reviewNote; }
    public void setReviewNote(String reviewNote) { this.reviewNote = reviewNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
}
