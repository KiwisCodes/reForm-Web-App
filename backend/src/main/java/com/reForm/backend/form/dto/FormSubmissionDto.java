package com.reForm.backend.form.dto;

import java.util.List;

public record FormSubmissionDto(
        FormStatus status,
        List<BlockValidationRule> rules
) {
}
