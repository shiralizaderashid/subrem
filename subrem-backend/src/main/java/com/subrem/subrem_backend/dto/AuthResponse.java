package com.subrem.subrem_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    /** Access token (JWT) for Authorization header. */
    private String token;
    /** Refresh token for obtaining new access token. */
    private String refreshToken;
    /** Access token expiry in seconds. */
    private Long expiresIn;
}
