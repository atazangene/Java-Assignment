package com.barnabus.mesh.gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Instant;
import java.util.Map;

@Configuration
public class MockJwtDecoderConfig {
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${OIDC_ISSUER:https://mock-issuer.local/}") String issuer,
            @Value("${OIDC_AUDIENCE:barnabus-api}") String audience) {
        return token -> {
            // Very permissive mock: builds a Jwt with minimal claims; replace with real decoder later.
            try {
                return new Jwt(token, Instant.now(), Instant.now().plusSeconds(3600),
                        Map.of("alg", "none"),
                        Map.of(
                                "iss", issuer,
                                "aud", audience,
                                "sub", "dev-user",
                                "scope", "task.submit task.read",
                                "tenant_id", "dev-tenant"
                        ));
            } catch (Exception e) {
                throw new JwtException("Invalid token", e);
            }
        };
    }
}


