package com.reForm.backend.submission.service;

import com.reForm.backend.core.exception.ResourceNotAccessedException;
import com.reForm.backend.form.dto.BlockValidationRule;
import com.reForm.backend.form.dto.FormStatus;
import com.reForm.backend.form.dto.FormSubmissionDto;
import com.reForm.backend.form.port.IFormQueryPort;
import com.reForm.backend.submission.dto.SubmissionDetailDto;
import com.reForm.backend.submission.dto.SubmissionResponseDto;
import com.reForm.backend.submission.entity.Submission;
import com.reForm.backend.submission.mapper.SubmissionMapper;
import com.reForm.backend.submission.port.ISubmissionProcessor;
import com.reForm.backend.submission.repository.SubmissionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

/**
 * SUBMISSION PROCESSOR SERVICE
 *
 * WHY THIS SERVICE EXISTS:
 * Encapsulates core business rules for form submissions:
 * 1. Mode 1 (Manual REST Submission): Validates that the form is PUBLISHED and enforces isRequired rules.
 * 2. Mode 2/3/4 (AI Conversational Submission): Persists validated field responses alongside the full
 *    chronological conversation transcript.
 * 3. Form Creator Queries: Provides secure, paginated submission history for workspace dashboards.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionProcessorImpl implements ISubmissionProcessor {

    private final SubmissionRepository repository;
    private final IFormQueryPort queryService;
    private final SubmissionMapper mapper;

    @Transactional
    @Override
    public SubmissionResponseDto saveSubmission(UUID formId, JsonNode answers, String userAgent) {
        return saveSubmissionInternal(formId, answers, null, userAgent);
    }

    @Transactional
    @Override
    public SubmissionResponseDto saveAiSubmission(UUID formId, JsonNode answers, JsonNode transcript, String userAgent) {
        log.info("🤖 [SUBMISSION PROCESSOR] Persisting AI submission with transcript for form: {}", formId);
        return saveSubmissionInternal(formId, answers, transcript, userAgent);
    }

    private SubmissionResponseDto saveSubmissionInternal(UUID formId, JsonNode answers, JsonNode transcript, String userAgent) {
        FormSubmissionDto form = queryService.fetchForm(formId);
        if (form.status() == FormStatus.DRAFT) {
            throw new ResourceNotAccessedException("The form is not published.");
        }

        if (form.rules() != null) {
            for (BlockValidationRule rule : form.rules()) {
                String key = rule.id().toString();
                if (rule.isRequired()) {
                    if (answers == null || answers.path(key).asString().isBlank()) {
                        throw new ResourceNotAccessedException("Field '" + key + "' cannot be empty");
                    }
                }
            }
        }

        Submission submission = new Submission();
        submission.setFormId(formId);
        submission.setAnswers(answers);
        submission.setTranscript(transcript);
        submission.setUserAgent(userAgent);
        return mapper.toResponseDto(repository.save(submission));
    }

    @Override
    public Page<SubmissionDetailDto> getSubmissionsForForm(UUID formId, UUID workspaceId, Pageable pageable) {
        // Enforce workspace-level multi-tenant isolation through form module port
        queryService.verifyFormInWorkspace(formId, workspaceId);

        Page<Submission> submissionsPage = repository.findByFormIdOrderByCreatedAtDesc(formId, pageable);
        return submissionsPage.map(mapper::toDetailDto);
    }
}
