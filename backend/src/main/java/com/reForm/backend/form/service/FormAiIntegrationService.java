package com.reForm.backend.form.service;

import com.reForm.backend.form.dto.*;
import com.reForm.backend.form.entity.Form;
import com.reForm.backend.form.entity.FormAiAgentProfile;
import com.reForm.backend.form.entity.block.AbstractBlock;
import com.reForm.backend.form.entity.block.conversationalBlock.ConversationalBlock;
import com.reForm.backend.form.entity.block.conversationalBlock.ConversationalGoal;
import com.reForm.backend.form.entity.block.conversationalBlock.RubricCriterion;
import com.reForm.backend.form.port.IFormAiPort;
import com.reForm.backend.form.repository.FormAiAgentProfileRepository;
import com.reForm.backend.form.repository.FormRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FormAiIntegrationService implements IFormAiPort {

    private final FormRepository formRepository;
    private final FormAiAgentProfileRepository profileRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<FormAiProfileDto> findAgentProfile(UUID formId) {
        return profileRepository.findByFormId(formId)
                .map(p -> new FormAiProfileDto(
                        p.getModelKey(),
                        p.getSystemPromptTemplate(),
                        p.getVoiceName(),
                        p.getTemperature()
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FormActiveBlockDto> findFirstConversationalBlock(UUID formId) {
        return formRepository.findById(formId)
                .flatMap(form -> form.getBlocks().stream()
                        .filter(ConversationalBlock.class::isInstance)
                        .map(ConversationalBlock.class::cast)
                        .findFirst())
                .map(this::toActiveBlockDto);
    }

    @Override
    @Transactional
    public void configureFillerPersona(
            UUID formId,
            String tone,
            String voiceName,
            String customInstructions,
            String targetBlockId,
            Float temperature) {

        Form form = formRepository.findById(formId).orElse(null);
        if (form == null) {
            return;
        }

        FormAiAgentProfile profile = profileRepository.findByFormId(formId)
                .orElseGet(() -> {
                    FormAiAgentProfile p = new FormAiAgentProfile();
                    p.setForm(form);
                    p.setModelKey("GEMINI_3_1_LIVE");
                    return p;
                });

        if (voiceName != null && !voiceName.isBlank()) {
            profile.setVoiceName(voiceName);
        }
        if (temperature != null) {
            profile.setTemperature(temperature);
        }

        String compiledPrompt = "[ROLE & PERSONA]\nYou are an AI Interviewer. Conversation tone: " + tone;
        if (customInstructions != null && !customInstructions.isBlank()) {
            compiledPrompt += "\n\n[CUSTOM INSTRUCTIONS]\n" + customInstructions;
        }
        profile.setSystemPromptTemplate(compiledPrompt);
        profileRepository.save(profile);

        if (targetBlockId != null && !targetBlockId.isBlank()) {
            for (AbstractBlock block : form.getBlocks()) {
                if (block.getId() != null
                        && block.getId().toString().equalsIgnoreCase(targetBlockId)
                        && block instanceof ConversationalBlock convBlock) {
                    convBlock.setPersona("[PERSONA]\nTone: " + tone);
                    if (voiceName != null && !voiceName.isBlank()) {
                        convBlock.setVoiceName(voiceName);
                    }
                    if (customInstructions != null && !customInstructions.isBlank()) {
                        convBlock.setPrompt(customInstructions);
                    }
                    break;
                }
            }
            formRepository.save(form);
        }
    }

    @Override
    @Transactional
    public Optional<String> publishForm(UUID formId) {
        return formRepository.findById(formId).map(form -> {
            form.setStatus(FormStatus.PUBLISHED);
            formRepository.save(form);
            return form.getSlug();
        });
    }

    @Override
    @Transactional
    public Optional<FormLayoutUpdateResultDto> appendBlocks(UUID formId, List<FormBlockAppendRequest> blockRequests) {
        return formRepository.findById(formId).map(form -> {
            for (FormBlockAppendRequest req : blockRequests) {
                AbstractBlock block = toEntityBlock(req);
                block.setSortOrder(form.getBlocks().size() + 1);
                form.getBlocks().add(block);
            }
            formRepository.save(form);
            return new FormLayoutUpdateResultDto(form.getTitle(), form.getBlocks().size());
        });
    }

    private FormActiveBlockDto toActiveBlockDto(ConversationalBlock block) {
        List<FormConversationalGoalDto> goals = block.getGoals() == null
                ? Collections.emptyList()
                : block.getGoals().stream()
                .map(g -> new FormConversationalGoalDto(g.key(), g.title(), g.description(), g.isRequired(), g.targetDataField()))
                .toList();

        List<FormRubricCriterionDto> rubric = block.getEvaluationRubric() == null
                ? Collections.emptyList()
                : block.getEvaluationRubric().stream()
                .map(r -> new FormRubricCriterionDto(r.criterionKey(), r.title(), r.weightPercentage(), r.scoringGuide()))
                .toList();

        return new FormActiveBlockDto(
                block.getId(),
                block.getType().name(),
                block.getLabel(),
                block.getPrompt(),
                block.getPersona(),
                block.getVoiceName(),
                goals,
                block.getAllowedToolNames() != null ? block.getAllowedToolNames() : Collections.emptyList(),
                block.getMaxQuestions(),
                block.getMaxTurnCount(),
                rubric
        );
    }

    private AbstractBlock toEntityBlock(FormBlockAppendRequest req) {
        Map<String, Object> merged = new HashMap<>();
        if (req.additionalProperties() != null) {
            merged.putAll(req.additionalProperties());
        }

        if ("CONVERSATIONAL".equalsIgnoreCase(req.blockType())) {
            merged.put("type", "CONVERSATIONAL");
            merged.put("label", req.label());
            merged.put("description", req.description());
            merged.put("required", req.required());
            merged.put("prompt", req.prompt());
            merged.put("persona", req.persona());
            merged.put("voiceName", req.voiceName());
            merged.put("maxQuestions", req.maxQuestions());
            if (req.goals() != null) {
                merged.put("goals", req.goals().stream()
                        .map(g -> new ConversationalGoal(g.key(), g.title(), g.description(), g.isRequired(), g.targetDataField()))
                        .toList());
            }
            if (req.allowedToolNames() != null) {
                merged.put("allowedToolNames", req.allowedToolNames());
            }
            if (req.maxTurnCount() != null) {
                merged.put("maxTurnCount", req.maxTurnCount());
            }
            if (req.evaluationRubric() != null) {
                merged.put("evaluationRubric", req.evaluationRubric().stream()
                        .map(r -> new RubricCriterion(r.criterionKey(), r.title(), r.weightPercentage(), r.scoringGuide()))
                        .toList());
            }
            return objectMapper.convertValue(merged, AbstractBlock.class);
        }

        merged.put("type", "STATIC");
        merged.put("staticType", req.staticType() != null ? req.staticType() : "SHORT_TEXT");
        merged.put("label", req.label());
        merged.put("description", req.description());
        merged.put("required", req.required());
        return objectMapper.convertValue(merged, AbstractBlock.class);
    }
}
