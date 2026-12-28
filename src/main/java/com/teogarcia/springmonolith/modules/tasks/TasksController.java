package com.teogarcia.springmonolith.modules.tasks;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.teogarcia.springmonolith.modules.tasks.dto.CreateTaskRequest;
import com.teogarcia.springmonolith.modules.tasks.dto.PaginatedTasksResponse;
import com.teogarcia.springmonolith.modules.tasks.dto.TaskResponse;
import com.teogarcia.springmonolith.modules.tasks.dto.UpdateTaskRequest;
import com.teogarcia.springmonolith.shared.exception.ErrorEnvelope;
import com.teogarcia.springmonolith.shared.openapi.ApiEnvelopeSchemas.PaginatedTasksSuccessEnvelope;
import com.teogarcia.springmonolith.shared.openapi.ApiEnvelopeSchemas.TaskSuccessEnvelope;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("${app.api-prefix:/api/v1}/tasks")
@Tag(name = "Tasks")
public class TasksController {

  private final TasksService service;

  public TasksController(TasksService service) {
    this.service = service;
  }

  @GetMapping
  @Operation(summary = "List tasks with pagination")
  @ApiResponse(
      responseCode = "200",
      description = "Paginated tasks",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = PaginatedTasksSuccessEnvelope.class)))
  public PaginatedTasksResponse list(
      @RequestParam(required = false) TaskStatus status,
      @RequestParam(required = false) @Min(0) @Max(10) Integer priority,
      @RequestParam(defaultValue = "1") @Min(1) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int pageSize) {
    return service.findAll(status, priority, page, pageSize);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get task by id")
  @ApiResponse(
      responseCode = "200",
      description = "Task found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = TaskSuccessEnvelope.class)))
  @ApiResponse(
      responseCode = "404",
      description = "Task not found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorEnvelope.class)))
  public TaskResponse getOne(@PathVariable String id) {
    return service.findOne(id);
  }

  @PostMapping
  @Operation(
      summary = "Create task",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              required = true,
              content =
                  @Content(
                      mediaType = MediaType.APPLICATION_JSON_VALUE,
                      schema = @Schema(implementation = CreateTaskRequest.class),
                      examples =
                          @ExampleObject(
                              name = "task",
                              value =
                                  """
                                  {
                                    "title": "Plan the release",
                                    "description": "Review the checklist",
                                    "priority": 3,
                                    "status": "PENDING"
                                  }
                                  """))))
  @ApiResponse(
      responseCode = "201",
      description = "Task created",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = TaskSuccessEnvelope.class),
              examples =
                  @ExampleObject(
                      name = "created",
                      value =
                          """
                          {
                            "success": true,
                            "statusCode": 201,
                            "timestamp": "2026-12-28T15:00:00.006Z",
                            "path": "/api/v1/tasks",
                            "method": "POST",
                            "data": {
                              "id": "93ec9d1edc8d48eb",
                              "title": "Plan the release",
                              "description": "Review the checklist",
                              "priority": 3,
                              "status": "PENDING",
                              "createdAt": "2026-12-28T15:00:00Z",
                              "updatedAt": "2026-12-28T15:00:00Z"
                            },
                            "meta": {
                              "requestId": "48249e48-654e-4b57-98db-582848205fc8",
                              "version": "1",
                              "duration": 6
                            }
                          }
                          """)))
  @ApiResponse(
      responseCode = "422",
      description = "Validation failed",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorEnvelope.class),
              examples =
                  @ExampleObject(
                      name = "blankTitle",
                      value =
                          """
                          {
                            "success": false,
                            "statusCode": 422,
                            "timestamp": "2026-12-28T15:00:01Z",
                            "path": "/api/v1/tasks",
                            "method": "POST",
                            "message": "Validation failed",
                            "error": "ValidationError",
                            "errors": {"title": ["must not be blank"]},
                            "meta": {"requestId": "4e4b21a8-7af6-4bd8-91c4-a74e0f886d46"}
                          }
                          """)))
  public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest req) {
    TaskResponse created = service.create(req);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Update task")
  @ApiResponse(
      responseCode = "200",
      description = "Task updated",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = TaskSuccessEnvelope.class)))
  @ApiResponse(
      responseCode = "404",
      description = "Task not found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorEnvelope.class)))
  @ApiResponse(
      responseCode = "422",
      description = "Validation failed",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorEnvelope.class)))
  public TaskResponse update(@PathVariable String id, @Valid @RequestBody UpdateTaskRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete task (soft delete)")
  @ApiResponse(responseCode = "204", description = "Task deleted", content = @Content)
  @ApiResponse(
      responseCode = "404",
      description = "Task not found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorEnvelope.class)))
  public ResponseEntity<Void> delete(@PathVariable String id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
