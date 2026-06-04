package com.uallace.ziplink_core.modules.user.model;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public enum UserRole {
    USER;

    public static UserRole fromSimpleGrantedAuthority(List<SimpleGrantedAuthority> roles) {
        if(roles.isEmpty()) throw new IllegalArgumentException("Roles cannot be null");

        String cleanedRole = roles.getFirst().toString()
                .replace("ROLE_", "")
                .trim();

        try {
            return UserRole.valueOf(cleanedRole);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown role");
        }

    }
}
