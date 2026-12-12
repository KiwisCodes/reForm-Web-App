package com.reForm.backend.form.dto;

public record FormConversationalGoalDto(
        String key,
        String title,
        String description,
        boolean isRequired,
        String targetDataField
) {}
