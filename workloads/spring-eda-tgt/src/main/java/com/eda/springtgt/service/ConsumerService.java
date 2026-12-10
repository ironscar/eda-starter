package com.eda.springtgt.service;

import java.time.Instant;
import java.util.UUID;

import static net.logstash.logback.argument.StructuredArguments.kv;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.Uuid;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.eda.springtgt.model.Task;
import com.eda.springtgt.dto.TaskEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerService {

    private final TaskService taskService;

    @KafkaListener(topics = "task-topic", concurrency = "2")
    public void consumeTask(
        @Payload() TaskEvent taskEvent,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_KEY) String key,
        @Header(KafkaHeaders.OFFSET) long offset,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.RECEIVED_TIMESTAMP) long eventCreatedTs,
        @Header("X-Service-Correlation-Id") String correlationId,
        Acknowledgment ack) {
        // use timestamp header to guage queue delay without having to look into payload
        log.info("Received task on consumer: {}, {}, {}, {}, {}, {}", kv("topic", topic), kv("key", key), kv("value", taskEvent), 
            kv("offset", offset), kv("partition", partition), kv("queueDelayMs", Instant.now().toEpochMilli() - eventCreatedTs));

        Task task = taskEvent.getTask();
        log.info("EventId and CorrelationId: {}, {}", kv("EventId", taskEvent.getEventId()), kv("CorrelationId", UUID.fromString(correlationId)));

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
                log.warn("Unknown event type: {}", kv("taskEventType", taskEvent.getEventType()));
        }
        ack.acknowledge();
    }

}
