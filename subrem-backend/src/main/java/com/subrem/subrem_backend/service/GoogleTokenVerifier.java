package com.subrem.subrem_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Verifies Google ID tokens via Google's tokeninfo endpoint.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleTokenVerifier {

    private static final String TOKENINFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token=";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.oauth.google.client-id:}")
    private String clientId;

    /**
     * Verifies the ID token and returns the email. Returns null if invalid.
     */
    public String verifyAndGetEmail(String idToken) {
        try {
            String url = TOKENINFO_URL + idToken;
            String response = restTemplate.getForObject(url, String.class);
            if (response == null) return null;
            JsonNode root = objectMapper.readTree(response);
            if (root.has("error")) return null;
            if (clientId != null && !clientId.isBlank() && root.has("aud")) {
                String aud = root.path("aud").asText();
                if (!clientId.equals(aud)) {
                    log.warn("Google token audience mismatch");
                    return null;
                }
            }
            if (!root.has("email")) return null;
            return root.path("email").asText();
        } catch (Exception e) {
            log.debug("Google token verification failed: {}", e.getMessage());
            return null;
        }
    }
}
