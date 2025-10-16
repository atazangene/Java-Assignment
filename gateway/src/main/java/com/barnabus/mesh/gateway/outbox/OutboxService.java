package com.barnabus.mesh.gateway.outbox;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.transaction.KafkaTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OutboxService {
    private final NamedParameterJdbcTemplate jdbc;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxService(NamedParameterJdbcTemplate jdbc, KafkaTemplate<String, String> kafkaTemplate) {
        this.jdbc = jdbc;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void writeAndPublishTaskCreated(UUID taskId, String payloadJson) {
        jdbc.update("insert into task_outbox(aggregate_id, type, payload, status) values (:agg, :type, cast(:payload as jsonb), 'PENDING')",
                new MapSqlParameterSource()
                        .addValue("agg", taskId)
                        .addValue("type", "task.created")
                        .addValue("payload", payloadJson));

        kafkaTemplate.executeInTransaction(kt -> {
            kt.send("task.created", taskId.toString(), payloadJson);
            return true;
        });

        jdbc.update("update task_outbox set status='PUBLISHED' where aggregate_id=:agg and type='task.created'",
                new MapSqlParameterSource().addValue("agg", taskId));
    }
}


