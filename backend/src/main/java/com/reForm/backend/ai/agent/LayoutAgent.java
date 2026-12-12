package com.reForm.backend.ai.agent;

import com.reForm.backend.ai.dto.AiConversationalBlockDto;
import com.reForm.backend.ai.event.FormLayoutModificationEvent;
import com.reForm.backend.ai.factory.BlockFactory;
import com.reForm.backend.form.dto.FormBlockAppendRequest;
import com.reForm.backend.form.dto.FormLayoutUpdateResultDto;
import com.reForm.backend.form.port.IFormAiPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * LAYOUT AGENT (Async Spring Event Listener & Mode 2 Co-Builder Engine Integration)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LayoutAgent {

    private final IFormAiPort formAiPort;
    private final BlockFactory blockFactory;

    @Async
    @EventListener
    public void handleLayoutModification(FormLayoutModificationEvent event) {
        log.info("🚀 [LAYOUT AGENT STARTED] Received FormLayoutModificationEvent for Form ID: {}, Intent: {}, SessionId: {}",
                event.formId(), event.userIntent(), event.sessionId());

        if (event.formId() == null) {
            log.warn("⚠️ [LAYOUT AGENT SKIPPED] Form ID is null. Cannot modify layout.");
            return;
        }

        try {
            List<FormBlockAppendRequest> blocksToAppend = (event.targetBlocks() != null && !event.targetBlocks().isEmpty())
                    ? event.targetBlocks()
                    : List.of(createBlockRequestFromIntent(event.userIntent() != null ? event.userIntent().toUpperCase() : ""));

            Optional<FormLayoutUpdateResultDto> result = formAiPort.appendBlocks(event.formId(), blocksToAppend);
            if (result.isEmpty()) {
                log.warn("❌ [LAYOUT AGENT ERROR] Form not found in PostgreSQL for ID: {}", event.formId());
                return;
            }

            log.info("✅ [LAYOUT AGENT COMPLETED] Updated Form '{}' (Total Blocks: {})",
                    result.get().formTitle(), result.get().totalBlocks());

        } catch (Exception e) {
            log.error("❌ [LAYOUT AGENT EXCEPTION] Failed to modify layout for Form ID: {}", event.formId(), e);
        }
    }

    private FormBlockAppendRequest createBlockRequestFromIntent(String intent) {
        if (intent.contains("CONTACT") || intent.contains("EMAIL")) {
            return new FormBlockAppendRequest(
                    "STATIC",
                    "EMAIL",
                    "Email Address",
                    "Please enter your primary email address.",
                    true,
                    null, null, null, null, null, null, null, null,
                    Collections.emptyMap()
            );
        } else if (intent.contains("PHONE")) {
            return new FormBlockAppendRequest(
                    "STATIC",
                    "PHONE",
                    "Phone Number",
                    "Please enter your contact phone number.",
                    false,
                    null, null, null, null, null, null, null, null,
                    Collections.emptyMap()
            );
        } else if (intent.contains("CONVERSATIONAL") || intent.contains("INTERVIEW")) {
            AiConversationalBlockDto dto = new AiConversationalBlockDto();
            dto.setLabel("AI Verbal Interview Block");
            dto.setPrompt("Evaluate candidate background and key competencies.");
            dto.setPersona("Professional Technical Recruiter");
            dto.setMaxQuestions(5);
            dto.setRequired(true);
            return blockFactory.build(dto);
        } else {
            return new FormBlockAppendRequest(
                    "STATIC",
                    "SHORT_TEXT",
                    formatLabelFromIntent(intent),
                    "Please provide your response below.",
                    false,
                    null, null, null, null, null, null, null, null,
                    Collections.emptyMap()
            );
        }
    }

    private String formatLabelFromIntent(String intent) {
        String cleaned = intent.replace("ADD_", "").replace("_SECTION", "").replace("_BLOCK", "").replace("_", " ");
        if (cleaned.isBlank()) {
            return "New Form Field";
        }
        return cleaned.substring(0, 1).toUpperCase() + cleaned.substring(1).toLowerCase();
    }
}
