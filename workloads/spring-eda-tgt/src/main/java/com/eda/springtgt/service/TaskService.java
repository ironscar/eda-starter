package com.eda.springtgt.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.eda.springtgt.domain.Task;
import com.eda.springtgt.repository.TaskRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public List<Task> getTasks(Integer limit) {
        return taskRepository.findAll(limit);
    }
    
    public Task createTask(Task task) {
        return taskRepository.insert(task.getTitle());
    }
    
    public Task updateTask(int id, Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Request body cannot be null");
        }
        return taskRepository.update(id, task);
    }

    public void deleteTask(int id) {
        int deletedCount = taskRepository.delete(id);
        if (deletedCount == 0) {
            throw new IllegalArgumentException("Task not found");
        }
    }
    
}
