package com.barnabus.mesh.worker.summarizer.kafka;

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

    @KafkaListener(topics = "agent.command.summarizer", groupId = "worker-summarizer")
    public void onCommand(ConsumerRecord<String, String> record) {
        String taskId = record.key();
        kafkaTemplate.send("agent.result", taskId, "{\"worker\":\"summarizer\",\"partial\":false,\"done\":true}");
    }
}


