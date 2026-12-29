package com.example.seatreservation.dto;

import com.example.seatreservation.entity.Seat;

public class ReservationRequest {

    private Long seatId;
    private String userId;

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}