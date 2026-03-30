package com.example.massageapp.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientId(Long clientId);
    List<Reservation> findByAssignedTherapistId(Long therapistId);

    @Query("""
            select r from Reservation r
            where r.assignedTherapist.id = :therapistId
              and r.status <> com.example.massageapp.reservation.ReservationStatus.CANCELLED
              and r.reservationStart < :end
              and r.reservationEnd > :start
            """)
    List<Reservation> findConflicts(Long therapistId, LocalDateTime start, LocalDateTime end);

    List<Reservation> findByReservationStartBeforeAndAttendanceStatus(LocalDateTime time, AttendanceStatus attendanceStatus);
}
