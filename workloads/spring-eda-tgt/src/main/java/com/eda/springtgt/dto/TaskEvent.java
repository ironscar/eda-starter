package com.eda.springtgt.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.eda.springtgt.model.Task;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private UUID eventId;
    private Date eventCreatedTs;
    private String userId;
    private String eventType;
    private Integer id;
    private String title;
    private Boolean completed;

    public Task getTask() {
        return Task.builder()
                .userId(this.userId)
                .id(this.id)
                .title(this.title)
                .completed(this.completed)
                .build();
    }

}
