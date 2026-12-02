package com.gokulraj.api.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class TaskDtos {

    private TaskDtos() {
    }

    public record TaskRequest(
            @NotBlank @Size(max = 140) String title,
            @Size(max = 1000) String description,
            TaskStatus status
    ) {
    }

    public record TaskResponse(
            Long id,
            String title,
            String description,
            TaskStatus status,
            String ownerEmail,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static TaskResponse from(Task task) {
            return new TaskResponse(
                    task.getId(),
                    task.getTitle(),
                    task.getDescription(),
                    task.getStatus(),
                    task.getOwner().getEmail(),
                    task.getCreatedAt(),
                    task.getUpdatedAt()
            );
        }
    }
}
