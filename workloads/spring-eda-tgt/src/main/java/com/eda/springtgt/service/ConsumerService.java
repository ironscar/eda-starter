package com.eda.springtgt.service;

import java.time.Instant;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.Uuid;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.eda.springtgt.domain.Task;
import com.eda.springtgt.domain.TaskEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerService {

    // required args constructor creates one constructor with this as param which autowires it automatically
    private final TaskService taskService;

    @KafkaListener(topics = "TASK-TOPIC", concurrency = "2")
    public void consumeTask(
        @Payload() TaskEvent taskEvent,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_KEY) String key,
        @Header(KafkaHeaders.OFFSET) long offset,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header("X-Service-Correlation-Id") String correlationId,
        Acknowledgment ack) {
        log.info("Received task on consumer: topic={}, key={}, value={}, offset={}, partition={}, receivedTs={}", 
            topic, key, taskEvent, offset, partition, Instant.now());

        Task task = taskEvent.getTask();
        log.info("EventId = {}, CorrelationId = {}", taskEvent.getEventId(), UUID.fromString(correlationId));

        switch(taskEvent.getEventType()) {
            case "TASK_CREATE":
                taskService.createTask(task);
                break;
            case "TASK_UPDATE":
                taskService.updateTask(task.getId(), task);
                break;
            case "TASK_DELETE":
                taskService.deleteTask(task.getId());
                break;
            default:
                log.warn("Unknown event type: {}", taskEvent.getEventType());
        }
        ack.acknowledge();
    }

}
