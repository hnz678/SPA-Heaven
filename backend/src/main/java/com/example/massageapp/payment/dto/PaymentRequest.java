package com.example.massageapp.payment.dto;

import com.example.massageapp.payment.PaymentKind;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(@NotNull Long reservationId, @NotNull PaymentKind kind, @NotNull @Positive BigDecimal amount) {
}
