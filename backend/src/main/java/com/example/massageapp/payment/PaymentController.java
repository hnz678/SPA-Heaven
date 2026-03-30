package com.example.massageapp.payment;

import com.example.massageapp.payment.dto.PaymentRequest;
import com.example.massageapp.payment.dto.PaymentResponse;
import com.example.massageapp.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public PaymentResponse pay(@AuthenticationPrincipal AppUserPrincipal principal,
                               @Valid @RequestBody PaymentRequest request) {
        return paymentService.makePayment(principal, request);
    }
}
