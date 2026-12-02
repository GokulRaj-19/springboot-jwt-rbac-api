package com.gokulraj.api.task;

import com.gokulraj.api.common.ApiException;
import com.gokulraj.api.task.TaskDtos.TaskRequest;
import com.gokulraj.api.task.TaskDtos.TaskResponse;
import com.gokulraj.api.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listMyTasks(User user) {
        return taskRepository.findAllByOwnerIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listAllTasksForAdmin() {
        return taskRepository.findAll()
                .stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional
    public TaskResponse createTask(User user, TaskRequest request) {
        Task task = new Task(
                request.title().trim(),
                request.description(),
                request.status(),
                user
        );
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(User user, Long taskId, TaskRequest request) {
        Task task = taskRepository.findByIdAndOwnerId(taskId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));

        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(User user, Long taskId) {
        Task task = taskRepository.findByIdAndOwnerId(taskId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
        taskRepository.delete(task);
    }
}
