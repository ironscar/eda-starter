package com.eda.springsrc.service;

import static net.logstash.logback.argument.StructuredArguments.kv;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.eda.springsrc.dto.TaskEvent;
import com.fasterxml.uuid.Generators;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor 
public class ProducerService {

    private final KafkaTemplate<String, TaskEvent> kafkaTemplate;

    public void sendTask(TaskEvent taskEvent) {
        log.info("Publish task event to Producer: {}", kv("taskEvent", taskEvent));

        // pass time of event creation into record to be injected as header to guage queue delay on consumer end without having to deserialize payload
        ProducerRecord<String, TaskEvent> rec = new ProducerRecord<>("TASK-TOPIC", null, taskEvent.getEventCreatedTs().getTime(), taskEvent.getId().toString(), taskEvent);
        rec.headers().add("X-Service-Correlation-Id", taskEvent.getCorrelationId().toString().getBytes());

        kafkaTemplate.send(rec)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Task sent to topic with offset: {}", kv("offset", result.getRecordMetadata().offset()));
                } else {
                    log.error("Failed to send task to topic: {}", kv("error", ex.getMessage()));
                }
            });
    }

}
