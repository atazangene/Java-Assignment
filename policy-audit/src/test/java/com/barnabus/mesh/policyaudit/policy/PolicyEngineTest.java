package com.barnabus.mesh.policyaudit.policy;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class PolicyEngineTest {
    @Test
    void allowWhenScopeMatches() {
        PolicyEngine engine = new PolicyEngine(new org.springframework.core.io.ClassPathResource("policy/policy.yaml"));
        var d = engine.decide("submit", Map.of("scope", "task.submit task.read"));
        assertThat(d.allow()).isTrue();
    }
}


