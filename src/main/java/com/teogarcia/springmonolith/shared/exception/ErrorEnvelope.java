package com.teogarcia.springmonolith.shared.exception;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorEnvelope(
    @Schema(requiredMode = RequiredMode.REQUIRED) boolean success,
    @Schema(requiredMode = RequiredMode.REQUIRED) int statusCode,
    @Schema(requiredMode = RequiredMode.REQUIRED) String timestamp,
    @Schema(requiredMode = RequiredMode.REQUIRED) String path,
    @Schema(requiredMode = RequiredMode.REQUIRED) String method,
    @Schema(requiredMode = RequiredMode.REQUIRED) String message,
    @Schema(requiredMode = RequiredMode.REQUIRED) String error,
    @Schema(description = "Validation messages by JSON field, query parameter, or body")
        Map<String, List<String>> errors,
    Map<String, String> meta) {}
