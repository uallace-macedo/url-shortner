package com.uallace.ziplink_core.modules.url.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UrlDTO(
        UUID id,
        String url,
        String identifier,
        String slug,
        int clickCount,
        Integer maxClickCount,
        OffsetDateTime createdAt,
        OffsetDateTime lastClickedAt
) {}
