package com.eda.springtgt.controller;

import io.awspring.cloud.sns.annotation.endpoint.NotificationMessageMapping;
import io.awspring.cloud.sns.annotation.endpoint.NotificationSubscriptionMapping;
import io.awspring.cloud.sns.annotation.handlers.NotificationSubject;
import io.awspring.cloud.sns.handlers.NotificationStatus;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/sns")
public class SnsConsumerController {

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
     * @param rawMessage the raw message received from SNS
     * @param subject the subject of the notification message (event type here)
     */
    @NotificationMessageMapping
    public void handleMessage(String rawMessage, @NotificationSubject String subject) {
        log.info("Notification received from SNS: {} with subject {}", rawMessage, subject);
    }
    
}
