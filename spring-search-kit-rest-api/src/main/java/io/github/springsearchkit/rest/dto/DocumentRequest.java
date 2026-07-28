package io.github.springsearchkit.rest.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record DocumentRequest(
        @NotBlank String id,
        Map<String, Object> source
) {}
