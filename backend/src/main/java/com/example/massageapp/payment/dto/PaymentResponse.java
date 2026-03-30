package com.example.massageapp.payment.dto;

import java.math.BigDecimal;

public record PaymentResponse(Long id, BigDecimal amount, String status, String referenceCode) {
}
