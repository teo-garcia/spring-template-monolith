package com.teogarcia.springmonolith.modules.tasks.dto;

import java.time.Instant;

import com.teogarcia.springmonolith.modules.tasks.Task;
import com.teogarcia.springmonolith.modules.tasks.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record TaskResponse(
    @Schema(requiredMode = RequiredMode.REQUIRED) String id,
    @Schema(requiredMode = RequiredMode.REQUIRED) String title,
    @Schema(requiredMode = RequiredMode.REQUIRED, nullable = true) String description,
    @Schema(requiredMode = RequiredMode.REQUIRED) TaskStatus status,
    @Schema(requiredMode = RequiredMode.REQUIRED) int priority,
    @Schema(requiredMode = RequiredMode.REQUIRED) Instant createdAt,
    @Schema(requiredMode = RequiredMode.REQUIRED) Instant updatedAt) {

  public static TaskResponse from(Task t) {
    return new TaskResponse(
        t.getId(),
        t.getTitle(),
        t.getDescription(),
        t.getStatus(),
        t.getPriority(),
        t.getCreatedAt(),
        t.getUpdatedAt());
  }
}
