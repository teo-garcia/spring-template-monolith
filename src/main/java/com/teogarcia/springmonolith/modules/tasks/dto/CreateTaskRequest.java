package com.teogarcia.springmonolith.modules.tasks.dto;

import com.teogarcia.springmonolith.modules.tasks.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
    @NotBlank
        @Size(max = 255, message = "must be at most 255 characters")
        @Pattern(regexp = NO_NULL_CHARACTER, message = NO_NULL_MESSAGE)
        String title,
    @Schema(nullable = true)
        @Size(max = 2000, message = "must be at most 2000 characters")
        @Pattern(regexp = NO_NULL_CHARACTER, message = NO_NULL_MESSAGE)
        String description,
    TaskStatus status,
    @Min(0) @Max(10) Integer priority) {

  /** PostgreSQL text cannot hold U+0000. */
  public static final String NO_NULL_CHARACTER = "[^\\u0000]*";

  public static final String NO_NULL_MESSAGE = "must not contain null characters";
}
