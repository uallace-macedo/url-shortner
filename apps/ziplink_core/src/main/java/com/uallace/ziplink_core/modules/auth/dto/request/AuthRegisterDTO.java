package com.uallace.ziplink_core.modules.auth.dto.request;

import com.uallace.ziplink_core.modules.user.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AuthRegisterDTO(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email provided is invalid")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}
