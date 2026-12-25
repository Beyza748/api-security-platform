package com.platform.auth.dto;

import com.platform.auth.Role;

public record UserProfileResponse(
        Long userId,
        String email,
        String fullName,
        Role role
) {}