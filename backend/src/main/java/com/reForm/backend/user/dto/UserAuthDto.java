package com.reForm.backend.user.dto;

import java.util.UUID;

/**
 * Auth-facing user credential/identity projection exported by the user module.
 */
public record UserAuthDto(
        UUID id,
        String email,
        String passwordHash,
        String role
) {}
