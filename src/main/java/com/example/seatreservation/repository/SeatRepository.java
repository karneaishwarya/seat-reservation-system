
package com.example.seatreservation.repository;

import com.example.seatreservation.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface SeatRepository extends JpaRepository<Seat, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :id")
    Optional<Seat> findByIdForUpdate(@Param("id") Long id);
    List<Seat> findByEvent_Id(Long eventId);

    List<Seat> findByEvent_IdAndStatus(
            Long eventId,
            String status
    );

    Optional<Seat> findByEvent_IdAndSeatNumber(
            Long eventId,
            String seatNumber
    );

}
