package com.reservation.service;

import com.reservation.dto.auth.AuthResponse;
import com.reservation.dto.auth.LoginRequest;
import com.reservation.dto.auth.RegisterRequest;
import com.reservation.model.User;
import com.reservation.repository.UserRepository;
import com.reservation.security.JwtTokenProvider;
import com.reservation.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private ReactiveAuthenticationManager authenticationManager;

    public Mono<AuthResponse> login(LoginRequest loginRequest) {
        return authenticateUser(loginRequest.getEmail(), loginRequest.getPassword())
                .map(this::generateAuthResponse);
    }

    public Mono<AuthResponse> register(RegisterRequest registerRequest) {
        // Check if email already exists
        return userRepository.existsByEmail(registerRequest.getEmail())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new RuntimeException("Email already in use"));
                    }
                    
                    // Validate password confirmation
                    if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
                        return Mono.error(new RuntimeException("Password confirmation does not match"));
                    }
                    
                    // Validate terms acceptance
                    if (!Boolean.TRUE.equals(registerRequest.getAcceptTerms())) {
                        return Mono.error(new RuntimeException("Terms and conditions must be accepted"));
                    }
                    
                    // Create new user
                    User user = new User();
                    user.setFirstName(registerRequest.getFirstName());
                    user.setLastName(registerRequest.getLastName());
                    user.setEmail(registerRequest.getEmail());
                    user.setPhoneNumber(registerRequest.getPhoneNumber());
                    user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
                    user.setIsActive(true);
                    user.setEmailVerified(false);
                    user.setMarketingConsent(Boolean.TRUE.equals(registerRequest.getAcceptMarketing()));
                    user.setProvider("LOCAL");
                    
                    return userRepository.save(user);
                })
                .flatMap(savedUser -> {
                    // Authenticate the newly registered user
                    return authenticateUser(savedUser.getEmail(), registerRequest.getPassword());
                })
                .map(this::generateAuthResponse);
    }

    public Mono<AuthResponse> refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) {
            return Mono.error(new RuntimeException("Invalid refresh token"));
        }

        Long userId = tokenProvider.getUserIdFromToken(refreshToken);
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                .map(user -> {
                    String newAccessToken = tokenProvider.generateTokenFromUserId(
                            user.getId(), user.getEmail(), user.getFirstName(), user.getLastName());
                    String newRefreshToken = tokenProvider.generateRefreshToken(
                            new UsernamePasswordAuthenticationToken(UserPrincipal.create(user), null));
                    
                    return new AuthResponse(
                            newAccessToken,
                            newRefreshToken,
                            (long) tokenProvider.getJwtExpirationInMs(),
                            mapToUserInfo(user)
                    );
                });
    }

    public Mono<AuthResponse.UserInfo> getCurrentUser(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userRepository.findById(userPrincipal.getId())
                .map(this::mapToUserInfo);
    }

    private Mono<Authentication> authenticateUser(String email, String password) {
        UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(email, password);
        return authenticationManager.authenticate(authToken);
    }

    private AuthResponse generateAuthResponse(Authentication authentication) {
        String accessToken = tokenProvider.generateToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(authentication);
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        return new AuthResponse(
                accessToken,
                refreshToken,
                (long) tokenProvider.getJwtExpirationInMs(),
                new AuthResponse.UserInfo(
                        userPrincipal.getId(),
                        userPrincipal.getFirstName(),
                        userPrincipal.getLastName(),
                        userPrincipal.getEmail(),
                        null, // Don't expose phone number in auth response for security
                        userPrincipal.isEmailVerified(),
                        null, // Profile image URL
                        null  // Created at
                )
        );
    }

    private AuthResponse.UserInfo mapToUserInfo(User user) {
        return new AuthResponse.UserInfo(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getEmailVerified(),
                user.getProfileImageUrl(),
                user.getCreatedAt()
        );
    }
}
