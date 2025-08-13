package com.reservation.controller;

import com.reservation.model.Court;
import com.reservation.repository.CourtRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/courts")
@Tag(name = "Courts", description = "Tennis court management endpoints")
public class CourtController {

    @Autowired
    private CourtRepository courtRepository;

    @GetMapping
    @Operation(
        summary = "Get all active courts", 
        description = "Retrieve a list of all active tennis courts"
    )
    @ApiResponse(
        responseCode = "200", 
        description = "Successfully retrieved courts list",
        content = @Content(
            mediaType = "application/json", 
            schema = @Schema(implementation = Court.class)
        )
    )
    public Flux<Court> getAllActiveCourts() {
        return courtRepository.findByIsActiveTrue();
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get court by ID", 
        description = "Retrieve a specific court by its unique identifier"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Court found",
            content = @Content(
                mediaType = "application/json", 
                schema = @Schema(implementation = Court.class)
            )
        ),
        @ApiResponse(responseCode = "404", description = "Court not found")
    })
    public Mono<ResponseEntity<Court>> getCourtById(
            @Parameter(description = "Court ID", required = true) @PathVariable Long id) {
        return courtRepository.findById(id)
                .filter(court -> court.getIsActive())
                .map(court -> ResponseEntity.ok(court))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/surface/{surfaceType}")
    public Flux<Court> getCourtsBySurfaceType(@PathVariable Court.SurfaceType surfaceType) {
        return courtRepository.findByIsActiveTrueAndSurfaceType(surfaceType);
    }

    @GetMapping("/search")
    public Flux<Court> searchCourts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minRate,
            @RequestParam(required = false) Double maxRate,
            @RequestParam(required = false) Court.SurfaceType surfaceType) {
        
        if (name != null && !name.trim().isEmpty()) {
            return courtRepository.findByNameContainingAndIsActiveTrue("%" + name + "%");
        }
        
        if (minRate != null && maxRate != null) {
            return courtRepository.findByHourlyRateBetweenAndIsActiveTrueOrderByHourlyRate(minRate, maxRate);
        }
        
        if (surfaceType != null) {
            return courtRepository.findByIsActiveTrueAndSurfaceType(surfaceType);
        }
        
        return courtRepository.findByIsActiveTrue();
    }
}
