package com.barnabus.mesh.gateway.policy;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class PolicyEnforcer {
    private final PolicyClient client;

    public PolicyEnforcer(PolicyClient client) {
        this.client = client;
    }

    public boolean check(Authentication auth, String action) {
        Map<String, Object> attrs = new HashMap<>();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            Object scope = jwt.getClaims().getOrDefault("scope", "");
            attrs.put("scope", scope.toString());
            attrs.put("tenant_id", jwt.getClaims().get("tenant_id"));
            attrs.put("sub", jwt.getSubject());
        }
        return client.decide(action, attrs).blockOptional().orElse(false);
    }
}


