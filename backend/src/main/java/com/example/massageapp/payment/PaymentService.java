package com.example.massageapp.payment;

import com.example.massageapp.audit.AuditService;
import com.example.massageapp.common.BusinessRuleException;
import com.example.massageapp.payment.dto.PaymentRequest;
import com.example.massageapp.payment.dto.PaymentResponse;
import com.example.massageapp.reservation.PaymentStatus;
import com.example.massageapp.reservation.Reservation;
import com.example.massageapp.reservation.ReservationService;
import com.example.massageapp.security.AppUserPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final ReservationService reservationService;
    private final AuditService auditService;

    public PaymentService(PaymentRepository paymentRepository, ReservationService reservationService, AuditService auditService) {
        this.paymentRepository = paymentRepository;
        this.reservationService = reservationService;
        this.auditService = auditService;
    }

    @PreAuthorize("hasAnyRole('CLIENT','FRONT_COUNTER')")
    @Transactional
    public PaymentResponse makePayment(AppUserPrincipal principal, PaymentRequest request) {
        Reservation reservation = reservationService.findById(request.reservationId());
        if (principal.role().name().equals("CLIENT") && !reservation.getClient().getId().equals(principal.id())) {
            throw new BusinessRuleException("Clients can only pay for their own reservations");
        }
        Payment payment = new Payment();
        payment.setReservation(reservation);
        payment.setKind(request.kind());
        payment.setAmount(request.amount());
        payment.setStatus("SUCCESS");
        payment.setReferenceCode("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        paymentRepository.save(payment);

        reservation.setPaymentStatus(request.kind() == PaymentKind.DEPOSIT ? PaymentStatus.DEPOSIT_PAID : PaymentStatus.PAID);
        auditService.log(principal.fullName(), "PAYMENT", "RESERVATION", String.valueOf(reservation.getId()), null, "Payment processed");
        return new PaymentResponse(payment.getId(), payment.getAmount(), payment.getStatus(), payment.getReferenceCode());
    }
}
