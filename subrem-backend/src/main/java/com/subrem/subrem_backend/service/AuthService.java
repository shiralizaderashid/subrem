package com.subrem.subrem_backend.service;

import com.subrem.subrem_backend.dto.*;
import com.subrem.subrem_backend.entity.User;
import com.subrem.subrem_backend.entity.UserSettings;
import com.subrem.subrem_backend.repository.UserRepository;
import com.subrem.subrem_backend.security.CustomUserDetails;
import com.subrem.subrem_backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final AppleTokenVerifier appleTokenVerifier;
    private final RefreshTokenService refreshTokenService;

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateToken(new CustomUserDetails(user));
        String refreshToken = refreshTokenService.create(user.getId());
        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .build();
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        var user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .defaultCurrency("USD")
                .timezone("UTC")
                .build();

        var settings = UserSettings.builder()
                .user(user)
                .emailNotif(true)
                .pushNotif(true)
                .smsNotif(false)
                .build();

        user.setSettings(settings);

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return buildAuthResponse(user);
    }

    /**
     * Google login/register: verifies ID token, finds or creates user by email, returns JWT + refresh token.
     */
    public AuthResponse loginWithGoogle(GoogleLoginRequest request) {
        String email = googleTokenVerifier.verifyAndGetEmail(request.getIdToken());
        if (email == null || email.isBlank()) {
            throw new RuntimeException("Invalid Google token");
        }
        User user = userRepository.findByEmail(email).orElseGet(() -> createOAuthUser(email, null));
        return buildAuthResponse(user);
    }

    /**
     * Apple login/register: verifies identity token, finds or creates user by email, returns JWT + refresh token.
     */
    public AuthResponse loginWithApple(AppleLoginRequest request) {
        AppleTokenVerifier.AppleTokenPayload payload = appleTokenVerifier.verifyAndGetPayload(request.getIdentityToken());
        if (payload == null) {
            throw new RuntimeException("Invalid Apple token");
        }
        String emailFromToken = payload.getEmail();
        String email = (emailFromToken != null && !emailFromToken.isBlank()) ? emailFromToken : request.getEmail();
        if (email == null || email.isBlank()) {
            throw new RuntimeException("Apple sign-in did not provide email. Use email in request on first sign-in.");
        }
        final String emailFinal = email;
        User user = userRepository.findByEmail(email).orElseGet(() -> createOAuthUser(emailFinal, request.getFullName()));
        return buildAuthResponse(user);
    }

    /**
     * Exchange valid refresh token for new access token and new refresh token (rotation).
     */
    public AuthResponse refresh(RefreshTokenRequest request) {
        Long userId = refreshTokenService.consumeAndGetUserId(request.getRefreshToken());
        if (userId == null) {
            throw new RuntimeException("Invalid or expired refresh token");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return buildAuthResponse(user);
    }

    /**
     * Revoke refresh token (logout).
     */
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revoke(request.getRefreshToken());
    }

    private User createOAuthUser(String email, String fullName) {
        User user = User.builder()
                .email(email)
                .password(null)
                .defaultCurrency("USD")
                .timezone("UTC")
                .build();
        UserSettings settings = UserSettings.builder()
                .user(user)
                .emailNotif(true)
                .pushNotif(true)
                .smsNotif(false)
                .build();
        user.setSettings(settings);
        return userRepository.save(user);
    }
}
