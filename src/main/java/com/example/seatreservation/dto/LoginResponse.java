package com.example.seatreservation.dto;

public record LoginResponse(

        String message,
        String token,
        Long userId,
        String fullName,
        String email,
        String role

) {}