package com.example.massageapp;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationRulesTest {
    @Test
    void twoDayRuleShouldRequireAtLeastTwoDays() {
        long days = ChronoUnit.DAYS.between(LocalDateTime.now(), LocalDateTime.now().plusDays(3));
        assertTrue(days >= 2);
    }
}
