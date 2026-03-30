package com.example.massageapp.therapist;

import com.example.massageapp.request.TherapistBlockRequest;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "therapist_block_times")
public class TherapistBlockTime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "therapist_id")
    private TherapistProfile therapist;

    @OneToOne(optional = false)
    @JoinColumn(name = "request_id")
    private TherapistBlockRequest sourceRequest;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    public Long getId() { return id; }
    public TherapistProfile getTherapist() { return therapist; }
    public void setTherapist(TherapistProfile therapist) { this.therapist = therapist; }
    public TherapistBlockRequest getSourceRequest() { return sourceRequest; }
    public void setSourceRequest(TherapistBlockRequest sourceRequest) { this.sourceRequest = sourceRequest; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
}
