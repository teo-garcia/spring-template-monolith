package com.teogarcia.springmonolith.modules.tasks.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

public record PaginatedTasksResponse(
    @Schema(requiredMode = RequiredMode.REQUIRED) List<TaskResponse> data,
    @Schema(requiredMode = RequiredMode.REQUIRED) PaginationMeta meta) {
  public record PaginationMeta(
      @Schema(requiredMode = RequiredMode.REQUIRED) long total,
      @Schema(requiredMode = RequiredMode.REQUIRED) int page,
      @Schema(requiredMode = RequiredMode.REQUIRED) int pageSize) {}
}
