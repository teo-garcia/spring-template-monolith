package com.teogarcia.springmonolith.modules.tasks.dto;

import static com.teogarcia.springmonolith.modules.tasks.dto.CreateTaskRequest.NO_NULL_CHARACTER;
import static com.teogarcia.springmonolith.modules.tasks.dto.CreateTaskRequest.NO_NULL_MESSAGE;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.teogarcia.springmonolith.modules.tasks.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Partial update. A field that is absent stays unchanged. {@code description} is nullable, so the
 * request records whether it was sent: an explicit {@code null} clears it.
 */
public class UpdateTaskRequest {

  @Size(max = 255, message = "must be at most 255 characters")
  @Pattern(regexp = NO_NULL_CHARACTER, message = NO_NULL_MESSAGE)
  @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
  private String title;

  @Size(max = 2000, message = "must be at most 2000 characters")
  @Pattern(regexp = NO_NULL_CHARACTER, message = NO_NULL_MESSAGE)
  private String description;

  private boolean descriptionSent;
  private TaskStatus status;

  @Min(0)
  @Max(10)
  private Integer priority;

  public UpdateTaskRequest() {}

  public String title() {
    return title;
  }

  public String description() {
    return description;
  }

  /** True when the request body contained a description, even if it was null. */
  public boolean descriptionSent() {
    return descriptionSent;
  }

  public TaskStatus status() {
    return status;
  }

  public Integer priority() {
    return priority;
  }

  @JsonSetter(nulls = Nulls.FAIL)
  public void setTitle(String title) {
    this.title = title;
  }

  @Schema(nullable = true)
  public void setDescription(String description) {
    this.description = description;
    this.descriptionSent = true;
  }

  @JsonSetter(nulls = Nulls.FAIL)
  public void setStatus(TaskStatus status) {
    this.status = status;
  }

  @JsonSetter(nulls = Nulls.FAIL)
  public void setPriority(Integer priority) {
    this.priority = priority;
  }
}
