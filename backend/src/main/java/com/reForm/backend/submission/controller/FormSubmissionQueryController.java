package com.reForm.backend.submission.controller;

import com.reForm.backend.submission.dto.SubmissionDetailDto;
import com.reForm.backend.submission.port.ISubmissionProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Exposes form submission queries owned by the submission module while preserving
 * the existing /api/v1/form/{formId}/submissions route without a form -> submission dependency.
 */
@RestController
@RequestMapping("api/v1/form")
@RequiredArgsConstructor
public class FormSubmissionQueryController {

    private final ISubmissionProcessor submissionProcessor;

    @GetMapping("{formId}/submissions")
    @PreAuthorize("@formSecurity.isMember(authentication, #formId)")
    public ResponseEntity<Page<SubmissionDetailDto>> getFormSubmissions(
            @PathVariable UUID formId,
            @RequestHeader("X-Workspace-Id") UUID workspaceId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<SubmissionDetailDto> submissions = submissionProcessor.getSubmissionsForForm(formId, workspaceId, pageable);
        return ResponseEntity.ok(submissions);
    }
}
