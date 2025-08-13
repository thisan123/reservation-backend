package com.reservation.controller;

import com.reservation.dto.auth.AuthResponse;
import com.reservation.dto.auth.LoginRequest;
import com.reservation.dto.auth.RegisterRequest;
import com.reservation.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User authentication and authorization endpoints")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @Operation(
        summary = "User login",
        description = "Authenticate user credentials and return JWT tokens",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = LoginRequest.class),
                examples = @ExampleObject(
                    value = "{\"email\":\"user@example.com\",\"password\":\"password123\"}"
                )
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Login successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AuthResponse.class)
            )
        ),
        @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public Mono<ResponseEntity<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        return authService.login(loginRequest)
                .map(authResponse -> ResponseEntity.ok(authResponse))
                .onErrorResume(e -> 
                    Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(null))
                );
    }

    @PostMapping("/register")
    @Operation(
        summary = "Register new user", 
        description = "Create a new user account with email and password",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = RegisterRequest.class),
                examples = @ExampleObject(
                    value = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john@example.com\",\"password\":\"password123\",\"confirmPassword\":\"password123\",\"acceptTerms\":true}"
                )
            )
        )
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201", 
            description = "User registered successfully",
            content = @Content(
                mediaType = "application/json", 
                schema = @Schema(implementation = AuthResponse.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Invalid input or user already exists")
    })
    public Mono<ResponseEntity<?>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return authService.register(registerRequest)
                .<ResponseEntity<?>>map(authResponse -> ResponseEntity.status(HttpStatus.CREATED).body(authResponse))
                .onErrorResume(e -> {
                    Map<String, String> error = Map.of("message", e.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error));
                });
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<?>> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken == null || refreshToken.isEmpty()) {
            return Mono.just(ResponseEntity.badRequest()
                    .body(Map.of("message", "Refresh token is required")));
        }

        return authService.refreshToken(refreshToken)
                .<ResponseEntity<?>>map(authResponse -> ResponseEntity.ok(authResponse))
                .onErrorResume(e -> {
                    Map<String, String> error = Map.of("message", e.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error));
                });
    }

    @GetMapping("/me")
    @Operation(
        summary = "Get current user info", 
        description = "Retrieve information about the currently authenticated user",
        security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "User info retrieved successfully",
            content = @Content(
                mediaType = "application/json", 
                schema = @Schema(implementation = AuthResponse.UserInfo.class)
            )
        ),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token")
    })
    public Mono<ResponseEntity<AuthResponse.UserInfo>> getCurrentUser(Authentication authentication) {
        return authService.getCurrentUser(authentication)
                .map(user -> ResponseEntity.ok(user))
                .onErrorResume(e -> 
                    Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .build())
                );
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<?>> logout() {
        // In a stateless JWT implementation, logout is typically handled client-side
        // by removing the token from storage. However, we can implement token blacklisting
        // if needed in the future.
        return Mono.just(ResponseEntity.ok(Map.of("message", "Successfully logged out")));
    }

    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, String>>> health() {
        return Mono.just(ResponseEntity.ok(Map.of("status", "OK", "service", "auth")));
    }
}
