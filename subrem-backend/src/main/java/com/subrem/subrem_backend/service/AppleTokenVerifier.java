package com.subrem.subrem_backend.service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Verifies Sign in with Apple identity tokens using Apple's JWKS.
 */
@Service
@Slf4j
public class AppleTokenVerifier {

    private static final String APPLE_KEYS_URL = "https://appleid.apple.com/auth/keys";

    @Value("${app.oauth.apple.client-id:}")
    private String clientId;

    private final RestTemplate restTemplate;

    public AppleTokenVerifier(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Verifies the identity token and returns the subject (Apple user id) and email from payload.
     * Email may be null if user chose to hide it (private relay can still be in sub).
     */
    public AppleTokenPayload verifyAndGetPayload(String identityToken) {
        try {
            String keysJson = restTemplate.getForObject(APPLE_KEYS_URL, String.class);
            if (keysJson == null) return null;
            JWKSet jwkSet = JWKSet.parse(keysJson);
            JWKSource<SecurityContext> keySource = new ImmutableJWKSet<>(jwkSet);
            JWSKeySelector<SecurityContext> keySelector = new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, keySource);
            ConfigurableJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
            processor.setJWSKeySelector(keySelector);
            JWTClaimsSet claims = processor.process(identityToken, null);
            String iss = claims.getIssuer();
            if (iss == null || !iss.equals("https://appleid.apple.com")) {
                log.warn("Apple token issuer invalid: {}", iss);
                return null;
            }
            String sub = claims.getSubject();
            String email = claims.getStringClaim("email");
            if (sub == null) return null;
            String aud = claims.getAudience() != null && !claims.getAudience().isEmpty()
                    ? claims.getAudience().get(0) : null;
            if (clientId != null && !clientId.isBlank() && aud != null && !clientId.equals(aud)) {
                log.warn("Apple token audience mismatch");
                return null;
            }
            return AppleTokenPayload.builder().sub(sub).email(email).build();
        } catch (Exception e) {
            log.debug("Apple token verification failed: {}", e.getMessage());
            return null;
        }
    }

    @lombok.Getter
    @lombok.Builder
    public static class AppleTokenPayload {
        private final String sub;
        private final String email;
    }
}
