package com.reForm.backend.submission.dto;

import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * SUBMISSION DETAIL DTO
 * 
 * WHY THIS DTO EXISTS:
 * When a form creator views the "Submissions" tab on their dashboard, this DTO delivers the complete
 * submission record for each candidate / respondent.
 * 
 * It includes:
 * 1. Structured answers (key-value field responses).
 * 2. Full conversation transcript (user & AI dialogue turns if conversational mode was used).
 * 3. Client metadata (device user-agent string).
 * 4. Submission timestamp (createdAt).
 */
public record SubmissionDetailDto(
        UUID id,
        UUID formId,
        JsonNode answers,
        JsonNode transcript,
        String userAgent,
        LocalDateTime createdAt
) {
}
