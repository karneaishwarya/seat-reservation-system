package com.example.seatreservation.dto;

import java.util.List;

public class BulkReserveSeatRequest {

    private List<Long> seatIds;

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }
}