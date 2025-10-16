package com.barnabus.mesh.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AgentResultConsumer {
    @KafkaListener(topics = "agent.result", groupId = "orchestrator")
    public void onResult(ConsumerRecord<String, String> record) {
        // TODO: aggregate and mark completion (stub)
    }
}


