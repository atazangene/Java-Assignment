package com.barnabus.mesh.policyaudit.policy;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/policy")
public class PolicyController {
    private final PolicyEngine engine;

    public PolicyController(PolicyEngine engine) {
        this.engine = engine;
    }

    @PostMapping("/decide/{action}")
    public ResponseEntity<?> decide(@PathVariable String action, @RequestBody Map<String, Object> attrs) {
        var d = engine.decide(action, attrs);
        return ResponseEntity.ok(Map.of("allow", d.allow(), "ruleId", d.ruleId()));
    }

    @PostMapping("/reload")
    public ResponseEntity<?> reload() {
        engine.reload();
        return ResponseEntity.accepted().build();
    }
}


