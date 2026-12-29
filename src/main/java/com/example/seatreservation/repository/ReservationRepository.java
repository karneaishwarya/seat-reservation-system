
package com.example.seatreservation.repository;

import com.example.seatreservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByIdempotencyKey(String idempotencyKey);

    long countByUserIdAndSeat_Event_Id(Long userId, Long eventId);

    boolean existsBySeat_Id(Long seatId);

    List<Reservation> findAllByBookingBatch_Id(Long bookingBatchId);

    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);
}
