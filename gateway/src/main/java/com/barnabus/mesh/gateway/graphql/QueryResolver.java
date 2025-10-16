package com.barnabus.mesh.gateway.graphql;

import com.barnabus.mesh.gateway.api.TaskStatus;
import com.barnabus.mesh.gateway.api.dto.TaskDto;
import com.barnabus.mesh.gateway.service.TaskService;
import com.barnabus.mesh.gateway.policy.PolicyEnforcer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.*;

record TaskConnection(List<TaskDto> nodes, PageInfo pageInfo) {}
record PageInfo(String endCursor, boolean hasNextPage) {}

@Controller
public class QueryResolver {
    private final TaskService taskService;
    private final PolicyEnforcer policyEnforcer;

    public QueryResolver(TaskService taskService, PolicyEnforcer policyEnforcer) {
        this.taskService = taskService;
        this.policyEnforcer = policyEnforcer;
    }

    @QueryMapping
    public TaskDto task(@Argument String id, @AuthenticationPrincipal Authentication auth) {
        if (!policyEnforcer.check(auth, "read")) {
            throw new RuntimeException("Forbidden");
        }
        return taskService.get(id).orElseThrow();
    }

    @QueryMapping
    public TaskConnection tasks(@Argument List<TaskStatus> status, @Argument Integer limit, @Argument String after, @AuthenticationPrincipal Authentication auth) {
        if (!policyEnforcer.check(auth, "read")) {
            throw new RuntimeException("Forbidden");
        }
        int pageSize = limit == null ? 20 : limit;
        Set<TaskStatus> statuses = status == null ? Collections.emptySet() : new HashSet<>(status);
        List<TaskDto> nodes = taskService.list(statuses, pageSize, after);
        String endCursor = nodes.isEmpty() ? after : nodes.get(nodes.size() - 1).getId();
        boolean hasNext = taskService.list(statuses, Integer.MAX_VALUE, endCursor).size() > 0;
        return new TaskConnection(nodes, new PageInfo(endCursor, hasNext));
    }
}


