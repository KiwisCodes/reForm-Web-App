package com.reForm.backend.form.dto;

public record FormAiProfileDto(
        String modelKey,
        String systemPromptTemplate,
        String voiceName,
        Float temperature
) {}
