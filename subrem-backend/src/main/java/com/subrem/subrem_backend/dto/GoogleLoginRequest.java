package com.subrem.subrem_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoogleLoginRequest {

    /** ID token from Google Sign-In (mobile or web). */
    @NotBlank(message = "Google ID token is required")
    private String idToken;
}
