package com.reForm.backend.form.dto;

import java.util.List;
import java.util.UUID;

public record FormActiveBlockDto(
        UUID id,
        String blockType,
        String label,
        String prompt,
        String persona,
        String voiceName,
        List<FormConversationalGoalDto> goals,
        List<String> allowedToolNames,
        Integer maxQuestions,
        Integer maxTurnCount,
        List<FormRubricCriterionDto> evaluationRubric
) {}
