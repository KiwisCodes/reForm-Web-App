package com.reForm.backend.ai.domain;

/**
 * AI session actor role, decoupled from the user module's persistence Role enum.
 */
public enum AiSessionRole {
    FORM_BUILDER,
    FORM_FILLER,
    ADMIN;

    public static AiSessionRole fromString(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return FORM_FILLER;
        }
        String normalized = rawRole.trim().replace("ROLE_", "").toUpperCase();
        try {
            return valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return FORM_BUILDER;
        }
    }
}
