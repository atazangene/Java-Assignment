package com.barnabus.mesh.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TaskCreatedConsumer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public TaskCreatedConsumer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "task.created", groupId = "orchestrator")
    public void onTaskCreated(ConsumerRecord<String, String> record) {
        String taskId = record.key();
        String payload = record.value();
        // Fan-out to two worker command topics based on type (simplified)
        kafkaTemplate.send("agent.command.classifier", taskId, payload);
        kafkaTemplate.send("agent.command.summarizer", taskId, payload);
    }
}


