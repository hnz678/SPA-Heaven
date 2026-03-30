package com.example.massageapp.reservation;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "reservation_status_history")
public class ReservationStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus toStatus;

    @Column(nullable = false, length = 150)
    private String actor;

    @Column(length = 300)
    private String note;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public ReservationStatus getFromStatus() { return fromStatus; }
    public void setFromStatus(ReservationStatus fromStatus) { this.fromStatus = fromStatus; }
    public ReservationStatus getToStatus() { return toStatus; }
    public void setToStatus(ReservationStatus toStatus) { this.toStatus = toStatus; }
    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Instant getCreatedAt() { return createdAt; }
}
