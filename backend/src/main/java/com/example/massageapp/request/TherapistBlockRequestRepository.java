package com.example.massageapp.request;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TherapistBlockRequestRepository extends JpaRepository<TherapistBlockRequest, Long> {
    List<TherapistBlockRequest> findByStatus(ApprovalStatus status);
    List<TherapistBlockRequest> findByTherapistId(Long therapistId);
}
