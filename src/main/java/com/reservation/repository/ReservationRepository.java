package com.reservation.repository;

import com.reservation.model.Reservation;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public interface ReservationRepository extends R2dbcRepository<Reservation, Long> {
    
    Flux<Reservation> findByUserId(Long userId);
    
    Flux<Reservation> findByCourtId(Long courtId);
    
    Flux<Reservation> findByUserIdAndStatus(Long userId, Reservation.ReservationStatus status);
    
    @Query("SELECT * FROM reservations WHERE user_id = :userId ORDER BY start_time DESC LIMIT :limit")
    Flux<Reservation> findRecentReservationsByUserId(Long userId, int limit);
    
    @Query("SELECT * FROM reservations WHERE court_id = :courtId AND start_time >= :startTime AND end_time <= :endTime")
    Flux<Reservation> findByCourtIdAndTimeBetween(Long courtId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT COUNT(*) FROM reservations WHERE court_id = :courtId AND " +
           "((start_time < :endTime AND end_time > :startTime)) AND " +
           "status IN ('CONFIRMED', 'PENDING')")
    Mono<Long> countConflictingReservations(Long courtId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT * FROM reservations WHERE start_time >= :startDate AND start_time < :endDate ORDER BY start_time")
    Flux<Reservation> findReservationsForDate(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(*) FROM reservations WHERE user_id = :userId AND status IN ('CONFIRMED', 'PENDING')")
    Mono<Long> countActiveReservationsByUserId(Long userId);
    
    @Query("UPDATE reservations SET status = :status, cancelled_at = :cancelledAt, cancellation_reason = :reason WHERE id = :id")
    Mono<Void> cancelReservation(Long id, Reservation.ReservationStatus status, LocalDateTime cancelledAt, String reason);
    
    @Query("SELECT * FROM reservations WHERE start_time BETWEEN :start AND :end AND status = 'CONFIRMED'")
    Flux<Reservation> findUpcomingConfirmedReservations(LocalDateTime start, LocalDateTime end);
}
