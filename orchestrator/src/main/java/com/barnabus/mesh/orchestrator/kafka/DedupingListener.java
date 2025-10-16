package com.barnabus.mesh.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

@Component
@EnableRetry
public class DedupingListener {
    private final NamedParameterJdbcTemplate jdbc;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public DedupingListener(NamedParameterJdbcTemplate jdbc, KafkaTemplate<String, String> kafkaTemplate) {
        this.jdbc = jdbc;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "task.created", groupId = "orchestrator")
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 200, multiplier = 2.0))
    public void onTaskCreated(ConsumerRecord<String, String> record) {
        String eventId = record.topic() + ":" + record.partition() + ":" + record.offset();
        boolean first = tryMarkProcessed(eventId, "task-created");
        if (!first) return; // deduped
        try {
            String taskId = record.key();
            String payload = record.value();
            // fan-out
            kafkaTemplate.send("agent.command.classifier", taskId, payload);
            kafkaTemplate.send("agent.command.summarizer", taskId, payload);
        } catch (Exception e) {
            // to DLQ
            kafkaTemplate.send("dlq.task", record.key(), record.value());
            throw e;
        }
    }

    private boolean tryMarkProcessed(String eventId, String handler) {
        int updated = jdbc.update("insert into dedupe(event_id, handler) values (:e,:h) on conflict do nothing",
                new MapSqlParameterSource().addValue("e", eventId).addValue("h", handler));
        return updated > 0;
    }
}


