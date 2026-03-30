package com.example.massageapp.user.dto;

public record ClientProfileResponse(
        String clientUuid,
        String photo,
        String name,
        String cellphone,
        String email,
        String address,
        String aptNumber,
        String city,
        String state,
        String country,
        String preferredTherapistGender
) {
}
