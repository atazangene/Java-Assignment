package com.barnabus.mesh.gateway.policy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
public class PolicyClient {
    private final WebClient client;

    public PolicyClient(@Value("${policy.url:http://localhost:8090}") String baseUrl) {
        this.client = WebClient.builder().baseUrl(baseUrl).build();
    }

    public Mono<Boolean> decide(String action, Map<String, Object> attrs) {
        return client.post().uri("/policy/decide/{action}", action)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(attrs)
                .retrieve()
                .bodyToMono(Map.class)
                .map(m -> Boolean.TRUE.equals(m.get("allow")));
    }
}


