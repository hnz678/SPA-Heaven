package com.example.massageapp.therapist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TherapistBlockTimeRepository extends JpaRepository<TherapistBlockTime, Long> {
    List<TherapistBlockTime> findByTherapistIdAndStartTimeLessThanAndEndTimeGreaterThan(Long therapistId, LocalDateTime end, LocalDateTime start);
}
