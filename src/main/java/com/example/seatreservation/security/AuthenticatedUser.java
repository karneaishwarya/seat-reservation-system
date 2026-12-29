package com.example.seatreservation.security;

public record AuthenticatedUser(
        Long userId,
        String email,
        String role
) {}