package com.barnabus.mesh.policyaudit.policy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Component
public class PolicyEngine {
    private final Resource policyResource;
    private volatile List<Map<String, Object>> rules;

    public PolicyEngine(@Value("${policy.file}") Resource policyResource) {
        this.policyResource = policyResource;
        reload();
    }

    @SuppressWarnings("unchecked")
    public synchronized void reload() {
        try (InputStream in = policyResource.getInputStream()) {
            Map<String, Object> m = new Yaml().load(in);
            this.rules = (List<Map<String, Object>>) m.getOrDefault("rules", List.of());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load policy", e);
        }
    }

    public Decision decide(String action, Map<String, Object> attrs) {
        for (Map<String, Object> rule : rules) {
            String rAction = String.valueOf(rule.get("action"));
            if (!action.equals(rAction)) continue;
            Map<String, Object> when = (Map<String, Object>) rule.getOrDefault("when", Map.of());
            String requiredScope = String.valueOf(when.getOrDefault("scope", ""));
            String scopes = String.valueOf(attrs.getOrDefault("scope", ""));
            if (!requiredScope.isEmpty() && scopes.contains(requiredScope)) {
                String effect = String.valueOf(rule.getOrDefault("effect", "deny"));
                return new Decision("allow".equalsIgnoreCase(effect), rule.get("id").toString());
            }
        }
        return new Decision(false, "no-match");
    }

    public record Decision(boolean allow, String ruleId) {}
}


