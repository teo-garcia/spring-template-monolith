package com.teogarcia.springmonolith.shared.openapi;

import java.time.Instant;

import com.teogarcia.springmonolith.modules.tasks.dto.PaginatedTasksResponse;
import com.teogarcia.springmonolith.modules.tasks.dto.TaskResponse;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

/** OpenAPI-only types describing the success envelopes emitted by TransformInterceptor. */
public final class ApiEnvelopeSchemas {

  private ApiEnvelopeSchemas() {}

  @Schema(name = "SuccessMeta")
  public record SuccessMeta(String requestId, String version, Long duration) {}

  @Schema(name = "TaskSuccessEnvelope")
  public record TaskSuccessEnvelope(
      @Schema(requiredMode = RequiredMode.REQUIRED) boolean success,
      @Schema(requiredMode = RequiredMode.REQUIRED) int statusCode,
      @Schema(requiredMode = RequiredMode.REQUIRED) Instant timestamp,
      @Schema(requiredMode = RequiredMode.REQUIRED) String path,
      @Schema(requiredMode = RequiredMode.REQUIRED) String method,
      @Schema(requiredMode = RequiredMode.REQUIRED) TaskResponse data,
      @Schema(requiredMode = RequiredMode.REQUIRED) SuccessMeta meta) {}

  @Schema(name = "PaginatedTasksSuccessEnvelope")
  public record PaginatedTasksSuccessEnvelope(
      @Schema(requiredMode = RequiredMode.REQUIRED) boolean success,
      @Schema(requiredMode = RequiredMode.REQUIRED) int statusCode,
      @Schema(requiredMode = RequiredMode.REQUIRED) Instant timestamp,
      @Schema(requiredMode = RequiredMode.REQUIRED) String path,
      @Schema(requiredMode = RequiredMode.REQUIRED) String method,
      @Schema(requiredMode = RequiredMode.REQUIRED) PaginatedTasksResponse data,
      @Schema(requiredMode = RequiredMode.REQUIRED) SuccessMeta meta) {}
}
