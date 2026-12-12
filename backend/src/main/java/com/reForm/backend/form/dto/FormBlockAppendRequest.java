package com.reForm.backend.form.dto;

import java.util.List;
import java.util.Map;

public record FormBlockAppendRequest(
        String blockType,
        String staticType,
        String label,
        String description,
        boolean required,
        String prompt,
        String persona,
        String voiceName,
        Integer maxQuestions,
        Integer maxTurnCount,
        List<String> allowedToolNames,
        List<FormConversationalGoalDto> goals,
        List<FormRubricCriterionDto> evaluationRubric,
        Map<String, Object> additionalProperties
) {}
