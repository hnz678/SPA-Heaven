package com.example.massageapp.therapist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TherapistProfileRepository extends JpaRepository<TherapistProfile, Long> {
    List<TherapistProfile> findByActiveTrueOrderByPriorityWeightDescIdAsc();
}
