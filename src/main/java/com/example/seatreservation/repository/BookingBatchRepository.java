
package com.example.seatreservation.repository;

import com.example.seatreservation.entity.BookingBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingBatchRepository
        extends JpaRepository<BookingBatch, Long> {

    Optional<BookingBatch> findByIdempotencyKey(
            String idempotencyKey
    );
}
