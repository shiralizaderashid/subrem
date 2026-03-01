package com.subrem.subrem_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Request for Sign in with Apple.
 * On first sign-in Apple may send user (name, email); on subsequent sign-ins only identityToken is sent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppleLoginRequest {

    /** Identity token (JWT) from Sign in with Apple. */
    @NotBlank(message = "Apple identity token is required")
    private String identityToken;

    /** Optional: full name (only provided on first authorization). */
    private String fullName;

    /** Optional: email (only provided on first authorization if user did not hide it). */
    private String email;
}
