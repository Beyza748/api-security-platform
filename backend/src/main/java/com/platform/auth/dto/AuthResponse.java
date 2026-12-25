package com.platform.auth.dto;

import com.platform.auth.Role;

public record AuthResponse(
        String accessToken,
        Long userId,
        String email,
        String fullName,
        Role role
) {}