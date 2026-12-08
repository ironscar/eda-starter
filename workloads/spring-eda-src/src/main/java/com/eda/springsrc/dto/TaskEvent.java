package com.eda.springsrc.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.UUIDClock;
import com.fasterxml.uuid.impl.TimeBasedEpochGenerator;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.eda.springsrc.model.Task;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonIgnore
    private UUID correlationId;

    private UUID eventId;
    private String userId;
    private String eventType;
    private Integer id;
    private String title;
    private Boolean completed;
    private Date eventCreatedTs;

    public TaskEvent(Task task, String taskEventType) {
        generateEventIds();
        userId = task.getUserId();
        eventType = taskEventType;
        id = task.getId();
        title = task.getTitle();
        completed = task.getCompleted();
    }

    public TaskEvent(int taskId, String taskEventType) {
        generateEventIds();
        id = taskId;
        eventType = taskEventType;
    }

    public Task getTask() {
        return Task.builder()
                .userId(userId)
                .id(id)
                .title(title)
                .completed(completed)
                .build();
    }

    private void generateEventIds() {
        // Make sure that the eventId, correlationId and eventCreatedTs are all based on the same time instant at UTC+0 which is zone-agnostic
        eventCreatedTs = new Date();
        TimeBasedEpochGenerator ug = Generators.timeBasedEpochGenerator(null, new UUIDClock() {
            @Override
            public long currentTimeMillis() {
                return eventCreatedTs.getTime();
            }
        });
        eventId = ug.generate();
        correlationId = ug.generate();
    }

}
