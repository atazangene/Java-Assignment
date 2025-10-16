package com.barnabus.mesh.gateway.graphql;

import com.barnabus.mesh.gateway.api.dto.SubmitTaskInput;
import com.barnabus.mesh.gateway.api.dto.SubmitTaskResult;
import com.barnabus.mesh.gateway.service.TaskService;
import com.barnabus.mesh.gateway.policy.PolicyEnforcer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MutationResolver {
    private final TaskService taskService;
    private final PolicyEnforcer policyEnforcer;

    public MutationResolver(TaskService taskService, PolicyEnforcer policyEnforcer) {
        this.taskService = taskService;
        this.policyEnforcer = policyEnforcer;
    }

    @MutationMapping
    public SubmitTaskResult submitTask(@Argument("input") SubmitTaskInput input, @AuthenticationPrincipal Authentication auth) {
        if (!policyEnforcer.check(auth, "submit")) {
            throw new RuntimeException("Forbidden");
        }
        var dto = taskService.submit(input);
        return new SubmitTaskResult(dto.getId(), dto.getCorrelationId(), dto.getStatus());
    }

    @MutationMapping
    public Boolean cancelTask(@Argument String id, @AuthenticationPrincipal Authentication auth) {
        if (!policyEnforcer.check(auth, "submit")) {
            throw new RuntimeException("Forbidden");
        }
        return taskService.cancel(id);
    }
}


