package com.teogarcia.springmonolith.modules.tasks.dto;

import static com.teogarcia.springmonolith.modules.tasks.dto.CreateTaskRequest.NO_NULL_CHARACTER;

import com.teogarcia.springmonolith.modules.tasks.TaskStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Partial update. A field that is absent stays unchanged. {@code description} is nullable, so the
 * request records whether it was sent: an explicit {@code null} clears it.
 */
public class UpdateTaskRequest {

  @Size(max = 255)
  @Pattern(regexp = NO_NULL_CHARACTER)
  @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
  private String title;

  @Size(max = 2000)
  @Pattern(regexp = NO_NULL_CHARACTER)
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

  public void setTitle(String title) {
    this.title = title;
  }

  public void setDescription(String description) {
    this.description = description;
    this.descriptionSent = true;
  }

  public void setStatus(TaskStatus status) {
    this.status = status;
  }

  public void setPriority(Integer priority) {
    this.priority = priority;
  }
}
