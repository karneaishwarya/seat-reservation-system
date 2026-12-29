package com.example.seatreservation.service;

import com.example.seatreservation.entity.Event;
import com.example.seatreservation.entity.Reservation;
import com.example.seatreservation.entity.Seat;
import com.example.seatreservation.enums.ReservationStatus;
import com.example.seatreservation.repository.EventRepository;
import com.example.seatreservation.repository.ReservationRepository;
import com.example.seatreservation.repository.SeatRepository;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.example.seatreservation.entity.BookingBatch;
import com.example.seatreservation.repository.BookingBatchRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HexFormat;
import java.util.stream.Collectors;

@Service
public class ReservationService {
    private static final Logger logger =
            LoggerFactory.getLogger(ReservationService.class);
    private static final long MAX_BOOKINGS_PER_USER = 2;

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final ReservationRepository reservationRepository;
    private final BookingBatchRepository bookingBatchRepository;

    public ReservationService(
            EventRepository eventRepository,
            SeatRepository seatRepository,
            ReservationRepository reservationRepository,
            BookingBatchRepository bookingBatchRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.reservationRepository = reservationRepository;
        this.bookingBatchRepository = bookingBatchRepository;
    }

    @Transactional( isolation = Isolation.READ_COMMITTED)
    public Reservation reserveSeat(
            Long eventId,
            Long userId,
            Long seatId,
            String idempotencyKey) {
        logger.info(
                "Booking request received: eventId={}, userId={}, seatId={}",
                eventId, userId, seatId
        );
        // 1. Check whether this request was already processed.
        Reservation existing =
                reservationRepository.findByIdempotencyKey(idempotencyKey)
                        .orElse(null);

        if (existing != null) {
            logger.info(
                    "Duplicate booking request detected for seatId={}",
                    seatId
            );
            return validateRetry(existing, userId, seatId, eventId);
        }

        // 2. Lock the event to protect the per-event booking limit.
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Event not found"));

        // Check again after acquiring the lock.
        // Another request may have processed the same key while we waited.
        existing = reservationRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        if (existing != null) {
            return validateRetry(existing, userId, seatId, eventId);
        }

        // 3. Lock the requested seat.
        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Seat not found"));

        // 4. Ensure the seat belongs to this event.
        if (!seat.getEvent().getId().equals(event.getId())) {
            throw new IllegalArgumentException(
                    "This seat does not belong to the requested event");
        }

        // 5. Check whether the seat is available.
        if (!"AVAILABLE".equals(seat.getStatus())
                || reservationRepository.existsBySeat_Id(seatId)) {
            throw new IllegalStateException("Seat is already reserved");
        }

        // 6. Enforce the user's booking limit for this event.
        long bookingCount =
                reservationRepository
                        .countByUserIdAndSeat_Event_Id(userId, eventId);

        if (bookingCount >= MAX_BOOKINGS_PER_USER) {
            logger.warn(
                    "Booking limit reached for userId={}, eventId={}",
                    userId, eventId
            );
            throw new IllegalStateException(
                    "Booking limit reached: maximum 2 seats per event");
        }

        // 7. Create the reservation.
        Reservation reservation = new Reservation();
        reservation.setSeat(seat);
        reservation.setUserId(userId);
        reservation.setIdempotencyKey(idempotencyKey);
        reservation.setStatus(ReservationStatus.PENDING_PAYMENT);

        Reservation savedReservation =
                reservationRepository.save(reservation);

        // 8. Update the seat in the same transaction.
        seat.setStatus("RESERVED");
        seatRepository.save(seat);
        logger.info(
                "Reservation created successfully: reservationId={}, seatId={}",
                savedReservation.getId(), seatId
        );
        return savedReservation;
    }

    private Reservation validateRetry(
            Reservation existing,
            Long userId,
            Long seatId,
            Long eventId) {

        if (!existing.getUserId().equals(userId)
                || !existing.getSeat().getId().equals(seatId)
                || !existing.getSeat().getEvent().getId().equals(eventId)) {
            throw new IllegalArgumentException(
                    "Idempotency key was already used for another request");
        }

        // Same key, same user and same seat: return the original booking.
        return existing;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<Reservation> reserveMultipleSeats(
            Long eventId,
            Long userId,
            List<Long> seatIds,
            String idempotencyKey) {

        logger.info(
                "Bulk booking request: eventId={}, userId={}, seatIds={}",
                eventId, userId, seatIds
        );

        // 1. Validate basic request details
        if (userId == null || eventId == null) {
            throw new IllegalArgumentException(
                    "User ID and Event ID are required"
            );
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 150) {
            throw new IllegalArgumentException(
                    "Valid idempotency key is required"
            );
        }

        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one seat must be selected"
            );
        }

        if (seatIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException(
                    "Invalid seat ID"
            );
        }

        if (seatIds.size() > MAX_BOOKINGS_PER_USER) {
            throw new IllegalArgumentException(
                    "Maximum 2 seats can be booked at a time"
            );
        }

        if (seatIds.stream().distinct().count() != seatIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate seat IDs are not allowed"
            );
        }

        // Always use a consistent seat ordering
        List<Long> sortedSeatIds = seatIds.stream()
                .sorted()
                .collect(Collectors.toList());

        // 2. Generate request fingerprint
        String fingerprint = generateFingerprint(
                userId, eventId, sortedSeatIds
        );

        // 3. Check whether booking batch already exists
        BookingBatch existingBatch =
                bookingBatchRepository
                        .findByIdempotencyKey(idempotencyKey)
                        .orElse(null);

        if (existingBatch != null) {
            return validateBatchRetry(
                    existingBatch, userId, eventId,
                    fingerprint
            );
        }

        // 4. Lock event
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Event not found"));

        // Check again after obtaining the event lock
        existingBatch = bookingBatchRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        if (existingBatch != null) {
            return validateBatchRetry(
                    existingBatch, userId, eventId,
                    fingerprint
            );
        }

        // 5. Lock and validate seats in ascending ID order
        List<Seat> lockedSeats = new ArrayList<>();

        for (Long seatId : sortedSeatIds) {

            Seat seat = seatRepository.findByIdForUpdate(seatId)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Seat not found: " + seatId
                            ));

            if (!seat.getEvent().getId().equals(event.getId())) {
                throw new IllegalArgumentException(
                        "Seat does not belong to requested event"
                );
            }

            if (!"AVAILABLE".equals(seat.getStatus())
                    || reservationRepository.existsBySeat_Id(seatId)) {

                throw new IllegalStateException(
                        "Seat already reserved: " + seatId
                );
            }

            lockedSeats.add(seat);
        }

        // 6. Check user's booking limit
        long existingBookingCount =
                reservationRepository
                        .countByUserIdAndSeat_Event_Id(
                                userId, eventId
                        );

        if (existingBookingCount + sortedSeatIds.size()
                > MAX_BOOKINGS_PER_USER) {

            throw new IllegalStateException(
                    "Booking limit reached: maximum 2 seats per event"
            );
        }

        // 7. Create one booking batch
        BookingBatch batch = new BookingBatch();

        batch.setUserId(userId);
        batch.setEventId(eventId);
        batch.setIdempotencyKey(idempotencyKey);
        batch.setRequestFingerprint(fingerprint);

        BookingBatch savedBatch =
                bookingBatchRepository.saveAndFlush(batch);

        // 8. Create individual reservations
        List<Reservation> reservations = new ArrayList<>();

        for (Seat seat : lockedSeats) {

            Reservation reservation = new Reservation();

            reservation.setSeat(seat);
            reservation.setUserId(userId);
            reservation.setBookingBatch(savedBatch);

            // Generate a unique child idempotency key
            reservation.setIdempotencyKey(
                    generateChildKey(idempotencyKey, seat.getId())
            );

            reservation.setStatus(
                    ReservationStatus.PENDING_PAYMENT
            );
            reservation.setExpiresAt(
                    LocalDateTime.now().plusMinutes(10)
            );

            reservations.add(reservation);

            seat.setStatus("RESERVED");
        }

        // 9. Save reservations and seat changes
        List<Reservation> savedReservations =
                reservationRepository.saveAll(reservations);

        seatRepository.saveAll(lockedSeats);

        logger.info(
                "Bulk booking successful: batchId={}, reservationCount={}",
                savedBatch.getId(), savedReservations.size()
        );

        return savedReservations;
    }

    private String generateFingerprint(
            Long userId,
            Long eventId,
            List<Long> sortedSeatIds) {

        try {
            String requestData =
                    userId + "|" +
                            eventId + "|" +
                            sortedSeatIds.stream()
                                    .map(String::valueOf)
                                    .collect(Collectors.joining(","));

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Unable to generate request fingerprint", e
            );
        }
    }

    private String generateChildKey(
            String batchKey,
            Long seatId) {

        try {
            String input = batchKey + "|" + seatId;

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    input.getBytes(StandardCharsets.UTF_8)
            );

            return "seat-" + HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Unable to generate child key", e
            );
        }
    }

    private List<Reservation> validateBatchRetry(
            BookingBatch existingBatch,
            Long userId,
            Long eventId,
            String fingerprint) {

        if (!existingBatch.getUserId().equals(userId)
                || !existingBatch.getEventId().equals(eventId)
                || !existingBatch.getRequestFingerprint()
                .equals(fingerprint)) {

            throw new IllegalArgumentException(
                    "Idempotency key already used for another request"
            );
        }

        return reservationRepository
                .findAllByBookingBatch_Id(existingBatch.getId());
    }
    public List<Reservation> getMyBookings(Long userId) {
        return reservationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }
}