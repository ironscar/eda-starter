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

    // required args constructor creates one constructor with this as param which autowires it automatically
    private final KafkaTemplate<String, TaskEvent> kafkaTemplate;

    public void sendTask(TaskEvent taskEvent) {
        log.info("ProducerService::sendTask()", kv("message", "Publish task event to Producer"), kv("taskEvent", taskEvent));

        ProducerRecord<String, TaskEvent> rec = new ProducerRecord<>("TASK-TOPIC", taskEvent.getId().toString(), taskEvent);
        rec.headers().add("X-Service-Correlation-Id", taskEvent.getCorrelationId().toString().getBytes());

        kafkaTemplate.send(rec)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("ProducerService::sendTask()", kv("message", "Task sent to offset"), kv("offset", result.getRecordMetadata().offset()));
                } else {
                    log.error("ProducerService::sendTask()", kv("message", "Failed to send task"), kv("error", ex.getMessage()));
                }
            });
    }

}
