package com.reservation.repository;

import com.reservation.model.Court;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CourtRepository extends R2dbcRepository<Court, Long> {
    
    Flux<Court> findByIsActiveTrue();
    
    Flux<Court> findBySurfaceType(Court.SurfaceType surfaceType);
    
    Flux<Court> findByIsActiveTrueAndSurfaceType(Court.SurfaceType surfaceType);
    
    @Query("SELECT * FROM courts WHERE LOWER(name) LIKE LOWER(:name) AND is_active = true")
    Flux<Court> findByNameContainingAndIsActiveTrue(String name);
    
    @Query("SELECT * FROM courts WHERE hourly_rate BETWEEN :minRate AND :maxRate AND is_active = true ORDER BY hourly_rate")
    Flux<Court> findByHourlyRateBetweenAndIsActiveTrueOrderByHourlyRate(Double minRate, Double maxRate);
    
    @Query("SELECT COUNT(*) FROM courts WHERE is_active = true")
    Mono<Long> countActiveCourts();
    
    @Query("UPDATE courts SET is_active = :active WHERE id = :id")
    Mono<Void> updateActiveStatus(Long id, Boolean active);
}
