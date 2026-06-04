package com.uallace.ziplink_core.modules.user.dto.response;

import java.util.UUID;

public record UserDTO (
        UUID id,
        String email,
        String name,
        String role
){}
