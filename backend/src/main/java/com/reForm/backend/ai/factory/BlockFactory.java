package com.reForm.backend.ai.factory;

import com.reForm.backend.ai.dto.AiBlockDto;
import com.reForm.backend.ai.dto.AiConversationalBlockDto;
import com.reForm.backend.ai.dto.AiStaticBlockDto;
import com.reForm.backend.form.dto.FormBlockAppendRequest;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;

/**
 * Converts AI block DTOs into module-boundary FormBlockAppendRequest contracts
 * so the ai module never instantiates or depends on form persistence entities.
 */
@Component
public class BlockFactory {

    public FormBlockAppendRequest build(AiBlockDto dto) {
        if (dto instanceof AiStaticBlockDto staticDto) {
            return new FormBlockAppendRequest(
                    "STATIC",
                    staticDto.getStaticType(),
                    staticDto.getLabel(),
                    null,
                    staticDto.isRequired(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    new HashMap<>(staticDto.getAdditionalProperties())
            );
        }
        if (dto instanceof AiConversationalBlockDto convDto) {
            return new FormBlockAppendRequest(
                    "CONVERSATIONAL",
                    null,
                    convDto.getLabel(),
                    null,
                    convDto.isRequired(),
                    convDto.getPrompt(),
                    convDto.getPersona(),
                    convDto.getVoiceName(),
                    convDto.getMaxQuestions(),
                    convDto.getMaxTurnCount(),
                    convDto.getAllowedToolNames(),
                    convDto.getGoals(),
                    convDto.getEvaluationRubric(),
                    Collections.emptyMap()
            );
        }
        throw new IllegalArgumentException("Unsupported AiBlockDto: " + dto.getClass());
    }
}
