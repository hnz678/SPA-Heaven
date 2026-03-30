package com.example.massageapp.reservation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MassageServiceRepository extends JpaRepository<MassageService, Long> {
}
