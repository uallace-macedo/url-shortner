package com.uallace.ziplink_core.modules.url.dto.request;

import jakarta.validation.constraints.Size;

public record UrlUpdateRequestDTO(
        @Size(min = 3, message = "Identifier must be at least {min} characters long")
        String identifier,
        Integer maxClickCount
) {}
