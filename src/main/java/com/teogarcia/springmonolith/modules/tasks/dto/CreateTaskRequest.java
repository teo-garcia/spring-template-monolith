package com.teogarcia.springmonolith.modules.tasks.dto;

import com.teogarcia.springmonolith.modules.tasks.TaskStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
    @NotBlank @Size(max = 255) @Pattern(regexp = NO_NULL_CHARACTER) String title,
    @Size(max = 2000) @Pattern(regexp = NO_NULL_CHARACTER) String description,
    TaskStatus status,
    @Min(0) @Max(10) Integer priority) {

  /** PostgreSQL text cannot hold U+0000. */
  public static final String NO_NULL_CHARACTER = "[^\\u0000]*";
}
