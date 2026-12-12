package com.reForm.backend.submission.port;

import com.reForm.backend.submission.dto.SubmissionDetailDto;
import com.reForm.backend.submission.dto.SubmissionResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

/**
 * SUBMISSION PROCESSOR PORT
 * 
 * WHY THIS PORT EXISTS:
 * Defines the core business contracts for:
 * 1. Persisting submissions from public REST requests (Mode 1).
 * 2. Persisting submissions + full dialogue transcripts from AI sessions (Mode 2/3/4).
 * 3. Querying paginated submissions for form owners/creators on their workspace dashboard.
 */
public interface ISubmissionProcessor {

    /**
     * Persists a standard manual submission from a public form filler (Mode 1).
     */
    SubmissionResponseDto saveSubmission(UUID formId, JsonNode answers, String userAgent);

    /**
     * Persists an AI conversational submission with both field answers and full dialogue transcript (Mode 2/3/4).
     */
    SubmissionResponseDto saveAiSubmission(UUID formId, JsonNode answers, JsonNode transcript, String userAgent);

    /**
     * Retrieves paginated submissions for a specific form, enforcing workspace ownership isolation.
     */
    Page<SubmissionDetailDto> getSubmissionsForForm(UUID formId, UUID workspaceId, Pageable pageable);
}
