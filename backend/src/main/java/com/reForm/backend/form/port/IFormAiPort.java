package com.reForm.backend.form.port;

import com.reForm.backend.form.dto.FormActiveBlockDto;
import com.reForm.backend.form.dto.FormAiProfileDto;
import com.reForm.backend.form.dto.FormBlockAppendRequest;
import com.reForm.backend.form.dto.FormLayoutUpdateResultDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port exposing form AI profile, conversational block context, and layout/publish mutations
 * to the ai module without leaking Form/FormAiAgentProfile entities or repositories.
 */
public interface IFormAiPort {

    Optional<FormAiProfileDto> findAgentProfile(UUID formId);

    Optional<FormActiveBlockDto> findFirstConversationalBlock(UUID formId);

    void configureFillerPersona(
            UUID formId,
            String tone,
            String voiceName,
            String customInstructions,
            String targetBlockId,
            Float temperature
    );

    Optional<String> publishForm(UUID formId);

    Optional<FormLayoutUpdateResultDto> appendBlocks(UUID formId, List<FormBlockAppendRequest> blocks);
}
