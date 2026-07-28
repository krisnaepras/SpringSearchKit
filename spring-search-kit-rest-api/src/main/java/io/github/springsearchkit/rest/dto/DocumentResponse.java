package io.github.springsearchkit.rest.dto;

public record DocumentResponse(
        String index,
        String id,
        String result,
        long version,
        boolean found
) {}
