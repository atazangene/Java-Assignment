package com.barnabus.mesh.gateway.service;

import com.barnabus.mesh.gateway.api.dto.SubmitTaskInput;
import com.barnabus.mesh.gateway.outbox.OutboxService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class TaskServiceTest {
    @Test
    void idempotencyReturnsSameTask() {
        OutboxService outbox = mock(OutboxService.class);
        TaskService svc = new TaskService(outbox);

        SubmitTaskInput in = new SubmitTaskInput();
        in.setIdempotencyKey("abc");
        in.setTaskType("classifier");
        in.setPayload("{}");

        var t1 = svc.submit(in);
        var t2 = svc.submit(in);

        assertThat(t1.getId()).isEqualTo(t2.getId());
    }
}


