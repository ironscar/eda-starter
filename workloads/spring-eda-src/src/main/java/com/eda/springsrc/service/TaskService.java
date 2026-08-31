package com.eda.springsrc.service;

import java.util.List;

import io.awspring.cloud.sns.core.SnsNotification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eda.springsrc.domain.Task;
import com.eda.springsrc.repository.TaskRepository;
import com.eda.springsrc.service.ProducerService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TaskService {

    private static final String TASK_TOPIC = "TASK_TOPIC";
    private static final String TASK_CREATE = "TASK_CREATE";
    private static final String TASK_UPDATE = "TASK_UPDATE";
    private static final String TASK_DELETE = "TASK_DELETE";

    private final TaskRepository taskRepository;
    private final ProducerService producerService;

    @Autowired
    public TaskService(TaskRepository taskRepository, ProducerService producerService) {
        this.taskRepository = taskRepository;
        this.producerService = producerService;
    }

    public List<Task> getTasks(Integer limit) {
        return taskRepository.findAll(limit);
    }

    public Task createTask(Task task) {
        Task t = taskRepository.insert(task.getTitle());
        producerService.sendMessage(TASK_TOPIC, t, TASK_CREATE);
        return t;
    }

    public Task updateTask(int id, Task task) {
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request body cannot be null");
        }
        Task t = taskRepository.update(id, task);
        if (t == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        producerService.sendMessage(TASK_TOPIC, t, TASK_UPDATE);
        return t;
    }

    public void deleteTask(int id) {
        int deletedCount = taskRepository.delete(id);
        if (deletedCount == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        producerService.sendMessage(TASK_TOPIC, Task.builder().id(id).build(), TASK_DELETE);
    }

}
