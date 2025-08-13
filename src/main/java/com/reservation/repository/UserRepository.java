package com.reservation.repository;

import com.reservation.model.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends R2dbcRepository<User, Long> {
    
    Mono<User> findByEmail(String email);
    
    Mono<Boolean> existsByEmail(String email);
    
    Mono<User> findByProviderAndProviderId(String provider, String providerId);
    
    Flux<User> findByIsActiveTrue();
    
    @Query("SELECT * FROM users WHERE LOWER(first_name) LIKE LOWER(:name) OR LOWER(last_name) LIKE LOWER(:name)")
    Flux<User> findByNameContaining(String name);
    
    @Query("SELECT COUNT(*) FROM users WHERE created_at >= :startDate AND created_at < :endDate")
    Mono<Long> countUsersRegisteredBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    
    @Query("UPDATE users SET is_active = :active WHERE id = :id")
    Mono<Void> updateActiveStatus(Long id, Boolean active);
    
    @Query("UPDATE users SET email_verified = true WHERE id = :id")
    Mono<Void> markEmailAsVerified(Long id);
}
