package com.uallace.ziplink_core.modules.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthLoginDTO(
        @NotBlank(message = "Email is required")
        @Email(message = "Email provided is invalid")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}
