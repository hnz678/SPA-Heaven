package com.example.massageapp.request.dto;

import jakarta.validation.constraints.NotBlank;

public record ApprovalDecisionDto(boolean approved, @NotBlank String note) {
}
