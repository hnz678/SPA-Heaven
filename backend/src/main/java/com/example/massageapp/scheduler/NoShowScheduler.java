package com.example.massageapp.scheduler;

import com.example.massageapp.audit.AuditService;
import com.example.massageapp.payment.Payment;
import com.example.massageapp.payment.PaymentKind;
import com.example.massageapp.payment.PaymentRepository;
import com.example.massageapp.reservation.AttendanceStatus;
import com.example.massageapp.reservation.Reservation;
import com.example.massageapp.reservation.ReservationRepository;
import com.example.massageapp.reservation.ReservationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class NoShowScheduler {
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;
    private final PaymentRepository paymentRepository;
    private final AuditService auditService;
    private final boolean enabled;
    private final BigDecimal fixedFee;

    public NoShowScheduler(ReservationRepository reservationRepository,
                           ReservationService reservationService,
                           PaymentRepository paymentRepository,
                           AuditService auditService,
                           @Value("${app.no-show.enabled}") boolean enabled,
                           @Value("${app.no-show.fixed-fee}") BigDecimal fixedFee) {
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
        this.paymentRepository = paymentRepository;
        this.auditService = auditService;
        this.enabled = enabled;
        this.fixedFee = fixedFee;
    }

    @Scheduled(cron = "0 0 23 * * *")
    @Transactional
    public void processNoShows() {
        if (!enabled) {
            return;
        }
        for (Reservation reservation : reservationRepository.findByReservationStartBeforeAndAttendanceStatus(LocalDateTime.now(), AttendanceStatus.PENDING)) {
            if (reservation.isNoShowCharged()) {
                continue;
            }
            reservationService.markNoShowAndCharge(reservation);
            Payment payment = new Payment();
            payment.setReservation(reservation);
            payment.setKind(PaymentKind.NO_SHOW_FEE);
            payment.setAmount(fixedFee);
            payment.setStatus("AUTO_CHARGED");
            payment.setReferenceCode("NS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            paymentRepository.save(payment);
            auditService.log("scheduler", "NO_SHOW_CHARGE", "RESERVATION", String.valueOf(reservation.getId()), null, "No-show fee charged");
        }
    }
}
