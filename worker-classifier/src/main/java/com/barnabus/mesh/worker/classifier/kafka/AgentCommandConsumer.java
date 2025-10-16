package com.barnabus.mesh.worker.classifier.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AgentCommandConsumer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public AgentCommandConsumer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "agent.command.classifier", groupId = "worker-classifier")
    public void onCommand(ConsumerRecord<String, String> record) {
        String taskId = record.key();
        // Simulate immediate result
        kafkaTemplate.send("agent.result", taskId, "{\"worker\":\"classifier\",\"partial\":false,\"done\":true}");
    }
}


