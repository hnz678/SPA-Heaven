package com.example.massageapp.auth.dto;

import com.example.massageapp.user.Role;

public record AuthResponse(String token, Long userId, String fullName, Role role) {
}
