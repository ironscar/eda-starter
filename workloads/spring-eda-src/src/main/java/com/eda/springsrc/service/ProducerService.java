package com.eda.springsrc.service;

import io.awspring.cloud.sns.core.SnsTemplate;
import org.springframework.stereotype.Service;

import com.eda.springsrc.domain.Task;

@Service
public class ProducerService {

    private final SnsTemplate snsTemplate;

    public ProducerService(SnsTemplate snsTemplate) {
        this.snsTemplate = snsTemplate;
    }

    public void sendMessage(String topicArn, Task message, String subject) {
        snsTemplate.sendNotification(topicArn, message, subject);
    }
    
}
