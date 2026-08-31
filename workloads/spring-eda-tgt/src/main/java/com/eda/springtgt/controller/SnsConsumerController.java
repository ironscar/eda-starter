package com.eda.springtgt.controller;

import io.awspring.cloud.sns.annotation.endpoint.NotificationMessageMapping;
import io.awspring.cloud.sns.annotation.endpoint.NotificationSubscriptionMapping;
import io.awspring.cloud.sns.annotation.handlers.NotificationMessage;
import io.awspring.cloud.sns.annotation.handlers.NotificationSubject;
import io.awspring.cloud.sns.handlers.NotificationStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.eda.springtgt.domain.Task;
import com.eda.springtgt.service.TaskService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/sns")
public class SnsConsumerController {

    private final TaskService taskService;

    @Autowired
    public SnsConsumerController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Initial confirmatio handshake to subscribe
     * @param status
     */
    @NotificationSubscriptionMapping
    public void handleSubscription(NotificationStatus status) {
        log.info("Subscription request received from SNS: {}", status.toString());
        status.confirmSubscription();
    }

    /**
     * Handle incoming notification messages from SNS
     * 
     * @param message the event payload received from SNS
     * @param subject the subject of the notification message (event type here)
     */
    @NotificationMessageMapping
    public void handleMessage(@NotificationMessage Task message, @NotificationSubject String subject) {
        log.info("Notification received from SNS: {} with subject {}", message, subject);
        switch(subject) {
            case "TASK_CREATE":
                taskService.createTask(message);
                log.info("Task created: {}", message);
                break;
            case "TASK_UPDATE":
                taskService.updateTask(message.getId(), message);
                log.info("Task updated: {}", message);
                break;
            case "TASK_DELETE":
                taskService.deleteTask(message.getId());
                log.info("Task deleted: {}", message);
                break;
            default:
                log.warn("Unknown subject received: {}", subject);
        }
    }
    
}
