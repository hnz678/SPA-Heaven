package com.example.massageapp.request;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReassignmentRequestRepository extends JpaRepository<ReassignmentRequest, Long> {
    List<ReassignmentRequest> findByStatus(ApprovalStatus status);
}
