package com.example.identity.dto.response;

import com.example.identity.model.constants.Role;

import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String email,
        Role role,
        LocalDateTime createdAt
) {}