package com.reForm.backend.form.dto;

public record FormRubricCriterionDto(
        String criterionKey,
        String title,
        int weightPercentage,
        String scoringGuide
) {}
