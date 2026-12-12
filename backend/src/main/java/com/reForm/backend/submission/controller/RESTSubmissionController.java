package com.reForm.backend.submission.controller;

import com.reForm.backend.form.port.IFormQueryPort;
import com.reForm.backend.submission.dto.SubmissionResponseDto;
import com.reForm.backend.submission.port.ISubmissionProcessor;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class RESTSubmissionController {

    private final ISubmissionProcessor processor;
    private final IFormQueryPort formQueryPort;

    @PostMapping("{slug}")
    public SubmissionResponseDto saveSubmission(@PathVariable String slug, @RequestBody JsonNode answers, HttpServletRequest request) {
        UUID formId = formQueryPort.findFormIdBySlug(slug);
        String userAgent = request.getHeader("User-Agent");
        return processor.saveSubmission(formId, answers, userAgent);
    }
}
