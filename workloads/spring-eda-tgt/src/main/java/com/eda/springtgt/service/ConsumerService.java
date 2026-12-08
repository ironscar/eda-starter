package com.eda.springtgt.service;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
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
    public void consumeTask(ConsumerRecord<String, TaskEvent> consumerRecord, Acknowledgment ack) {
        log.info("Received task on consumer: topic={}, key={}, value={}, offset={}, partition={}", 
            consumerRecord.topic(), consumerRecord.key(), consumerRecord.value(), consumerRecord.offset(), consumerRecord.partition());

        TaskEvent taskEvent = consumerRecord.value();
        Task task = taskEvent.getTask();

        log.info("EventId = {}, CorrelationId = {}", taskEvent.getEventId(), taskEvent.getCorrelationId());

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
