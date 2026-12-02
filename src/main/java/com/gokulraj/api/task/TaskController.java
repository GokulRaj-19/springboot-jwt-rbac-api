package com.gokulraj.api.task;

import com.gokulraj.api.task.TaskDtos.TaskRequest;
import com.gokulraj.api.task.TaskDtos.TaskResponse;
import com.gokulraj.api.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public List<TaskResponse> listMyTasks(@AuthenticationPrincipal User user) {
        return taskService.listMyTasks(user);
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponse> createTask(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody TaskRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(user, request));
    }

    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request
    ) {
        return taskService.updateTask(user, id, request);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@AuthenticationPrincipal User user, @PathVariable Long id) {
        taskService.deleteTask(user, id);
    }

    @GetMapping("/admin/tasks")
    @PreAuthorize("hasRole('ADMIN')")
    public List<TaskResponse> listAllTasks() {
        return taskService.listAllTasksForAdmin();
    }
}
