package com.uallace.ziplink_core.modules.url.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record UrlCreateRequestDTO(
        @NotBlank(message = "Url is required")
        @URL(
                protocol = "https",
                message = "Please provide a secure valid URL"
        )
        String url,

        @NotBlank(message = "Identifier is required")
        @Size(min = 3, message = "Identifier must be at least {min} characters long")
        String identifier,

        Integer maxClickCount
) {}
