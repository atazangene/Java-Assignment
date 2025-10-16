package com.barnabus.mesh.gateway.service;

import com.barnabus.mesh.gateway.api.TaskStatus;
import com.barnabus.mesh.gateway.api.dto.SubmitTaskInput;
import com.barnabus.mesh.gateway.api.dto.TaskDto;
import com.barnabus.mesh.gateway.outbox.OutboxService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TaskService {
    private final Map<String, TaskDto> tasksById = new ConcurrentHashMap<>();
    private final Map<String, String> idByIdempotency = new ConcurrentHashMap<>();
    private final OutboxService outboxService;

    public TaskService(OutboxService outboxService) {
        this.outboxService = outboxService;
    }

    @CacheEvict(cacheNames = {"task","tasks"}, allEntries = true)
    public synchronized TaskDto submit(SubmitTaskInput input) {
        String existingId = idByIdempotency.get(input.getIdempotencyKey());
        if (existingId != null) {
            return tasksById.get(existingId);
        }
        String id = UUID.randomUUID().toString();
        String now = Instant.now().toString();
        TaskDto dto = new TaskDto();
        dto.setId(id);
        dto.setStatus(TaskStatus.PENDING);
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);
        dto.setCorrelationId(UUID.randomUUID().toString());
        dto.setProgress(0);
        dto.setResults(null);
        dto.setAuditRefs(new String[]{});
        tasksById.put(id, dto);
        idByIdempotency.put(input.getIdempotencyKey(), id);
        // publish outbox + Kafka
        outboxService.writeAndPublishTaskCreated(UUID.fromString(id),
                "{\"taskId\":\"" + id + "\",\"type\":\"" + input.getTaskType() + "\"}");
        return dto;
    }

    @CacheEvict(cacheNames = {"task","tasks"}, allEntries = true)
    public boolean cancel(String id) {
        TaskDto dto = tasksById.get(id);
        if (dto == null) return false;
        dto.setStatus(TaskStatus.FAILED);
        dto.setUpdatedAt(Instant.now().toString());
        return true;
    }

    @Cacheable(cacheNames = "task", key = "#id", unless = "#result.isEmpty()")
    public Optional<TaskDto> get(String id) {
        return Optional.ofNullable(tasksById.get(id));
    }

    @Cacheable(cacheNames = "tasks", key = "#statuses?.toString().concat('-').concat(#limit).concat('-').concat(#after?:'')")
    public List<TaskDto> list(Set<TaskStatus> statuses, int limit, String after) {
        List<TaskDto> all = new ArrayList<>(tasksById.values());
        all.sort(Comparator.comparing(TaskDto::getCreatedAt));
        int start = 0;
        if (after != null && !after.isEmpty()) {
            for (int i = 0; i < all.size(); i++) {
                if (Objects.equals(all.get(i).getId(), after)) { start = i + 1; break; }
            }
        }
        List<TaskDto> filtered = new ArrayList<>();
        for (int i = start; i < all.size() && filtered.size() < limit; i++) {
            TaskDto t = all.get(i);
            if (statuses == null || statuses.isEmpty() || statuses.contains(t.getStatus())) {
                filtered.add(t);
            }
        }
        return filtered;
    }
}


