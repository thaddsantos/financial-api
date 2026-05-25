package com.financialapi.bff.security;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class AuthTokenService {
    private static final Logger log = LoggerFactory.getLogger(AuthTokenService.class);

    private final WebClient webClient;

    @Value("${app.auth.url:http://localhost:8083}")
    private String authUrl;

    @Value("${app.auth.client.id:bff-client}")
    private String clientId;

    @Value("${app.auth.client.secret:bff-secret}")
    private String clientSecret;

    private final AtomicReference<CachedToken> cache = new AtomicReference<>();

    public Mono<String> getAccessToken() {
        CachedToken t = cache.get();
        if (t != null && Instant.now().isBefore(t.expiry)) {
            return Mono.just(t.token);
        }

        log.info("Requesting new access token from Authorization Server");
        // Validate client credentials
        if (clientId == null || clientId.isBlank() || clientSecret == null || clientSecret.isBlank()) {
            String msg = "Auth client credentials are not configured";
            log.error(msg);
            return Mono.error(new IllegalStateException(msg));
        }

        return webClient.post()
                .uri(authUrl + "/oauth2/token")
                .headers(h -> h.setBasicAuth(clientId, clientSecret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "client_credentials"))
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(body -> {
                    String token = (String) body.get("access_token");
                    if (token == null || token.isBlank()) {
                        log.error("Authorization server returned no access_token");
                        return Mono.error(new IllegalStateException("No access_token in response"));
                    }
                    Integer expiresIn = body.containsKey("expires_in") ? ((Number) body.get("expires_in")).intValue() : 3600;
                    Instant expiry = Instant.now().plusSeconds(expiresIn - 30);
                    cache.set(new CachedToken(token, expiry));
                    return Mono.just(token);
                })
                .doOnError(err -> log.error("Error obtaining token: {}", err.getMessage()));
    }

    record CachedToken(String token, Instant expiry) {}
}
