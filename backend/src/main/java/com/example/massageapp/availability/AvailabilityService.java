package com.example.massageapp.availability;

import com.example.massageapp.availability.dto.AvailabilityResponse;
import com.example.massageapp.common.ResourceNotFoundException;
import com.example.massageapp.reservation.MassageService;
import com.example.massageapp.reservation.MassageServiceRepository;
import com.example.massageapp.reservation.ReservationRepository;
import com.example.massageapp.therapist.TherapistBlockTimeRepository;
import com.example.massageapp.therapist.TherapistProfile;
import com.example.massageapp.therapist.TherapistProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class AvailabilityService {
    private final MassageServiceRepository massageServiceRepository;
    private final TherapistProfileRepository therapistProfileRepository;
    private final TherapistBlockTimeRepository therapistBlockTimeRepository;
    private final ReservationRepository reservationRepository;

    public AvailabilityService(MassageServiceRepository massageServiceRepository,
                               TherapistProfileRepository therapistProfileRepository,
                               TherapistBlockTimeRepository therapistBlockTimeRepository,
                               ReservationRepository reservationRepository) {
        this.massageServiceRepository = massageServiceRepository;
        this.therapistProfileRepository = therapistProfileRepository;
        this.therapistBlockTimeRepository = therapistBlockTimeRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<AvailabilityResponse> findAvailableSlots(LocalDate date, Long serviceId, String preferredGender) {
        MassageService service = massageServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        List<AvailabilityResponse> result = new ArrayList<>();
        LocalDateTime current = LocalDateTime.of(date, LocalTime.of(9, 0));
        LocalDateTime close = LocalDateTime.of(date, LocalTime.of(20, 0));

        while (!current.plusMinutes(service.getDurationMinutes()).isAfter(close)) {
            LocalDateTime end = current.plusMinutes(service.getDurationMinutes());
            TherapistProfile therapist = pickTherapist(current, end, preferredGender);
            if (therapist != null) {
                result.add(new AvailabilityResponse(current, end, therapist.getId(), therapist.getUser().getFullName()));
            }
            current = current.plusMinutes(30);
        }
        return result;
    }

    public TherapistProfile pickTherapist(LocalDateTime start, LocalDateTime end, String preferredGender) {
        return therapistProfileRepository.findByActiveTrueOrderByPriorityWeightDescIdAsc().stream()
                .filter(t -> preferredGender == null || preferredGender.isBlank() || preferredGender.equalsIgnoreCase(t.getGender()))
                .filter(t -> therapistBlockTimeRepository.findByTherapistIdAndStartTimeLessThanAndEndTimeGreaterThan(t.getId(), end, start).isEmpty())
                .filter(t -> reservationRepository.findConflicts(t.getId(), start, end).isEmpty())
                .min(Comparator.comparingInt((TherapistProfile t) -> reservationRepository.findByAssignedTherapistId(t.getId()).size())
                        .thenComparing((TherapistProfile t) -> -t.getPriorityWeight())
                        .thenComparing(TherapistProfile::getId))
                .orElse(null);
    }
}
