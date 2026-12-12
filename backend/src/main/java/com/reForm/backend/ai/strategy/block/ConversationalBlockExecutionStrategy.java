package com.reForm.backend.ai.strategy.block;

import com.reForm.backend.form.dto.FormActiveBlockDto;
import com.reForm.backend.form.dto.FormConversationalGoalDto;
import com.reForm.backend.form.dto.FormRubricCriterionDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ConversationalBlockExecutionStrategy implements IBlockExecutionStrategy {

    @Override
    public boolean supports(String blockType) {
        return "CONVERSATIONAL".equalsIgnoreCase(blockType);
    }

    @Override
    public String compileGoalSection(FormActiveBlockDto block) {
        if (block == null || !supports(block.blockType())) {
            return "";
        }

        List<FormConversationalGoalDto> goals = block.goals();
        if (goals == null || goals.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[INTERVIEW GOALS CHECKLIST]").append(System.lineSeparator());
        sb.append("Cover the following topics with the respondent during this conversational section:").append(System.lineSeparator());

        for (FormConversationalGoalDto goal : goals) {
            sb.append("- [ ] ").append(goal.key()).append(": ").append(goal.title());
            if (goal.description() != null && !goal.description().isBlank()) {
                sb.append(" (").append(goal.description()).append(")");
            }
            if (goal.isRequired()) {
                sb.append(" [REQUIRED]");
            }
            sb.append(System.lineSeparator());
        }

        return sb.toString();
    }

    @Override
    public List<Map<String, Object>> filterAllowedTools(FormActiveBlockDto block, List<Map<String, Object>> globalTools) {
        if (block == null || !supports(block.blockType()) || globalTools == null || globalTools.isEmpty()) {
            return globalTools != null ? globalTools : Collections.emptyList();
        }

        List<String> allowedToolNames = block.allowedToolNames();
        if (allowedToolNames == null || allowedToolNames.isEmpty()) {
            return globalTools;
        }

        List<Map<String, Object>> filteredGroup = new ArrayList<>();
        for (Map<String, Object> toolGroup : globalTools) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> declarations = (List<Map<String, Object>>) toolGroup.get("functionDeclarations");
            if (declarations == null) {
                filteredGroup.add(toolGroup);
                continue;
            }

            List<Map<String, Object>> allowedDeclarations = declarations.stream()
                    .filter(decl -> {
                        String name = (String) decl.get("name");
                        return name != null && allowedToolNames.contains(name);
                    })
                    .toList();

            if (!allowedDeclarations.isEmpty()) {
                filteredGroup.add(Map.of("functionDeclarations", allowedDeclarations));
            }
        }

        log.info("🎯 Scoped {} tool declaration groups to allowed whitelist: {}", filteredGroup.size(), allowedToolNames);
        return filteredGroup;
    }

    @Override
    public String resolveVoiceName(FormActiveBlockDto block) {
        if (block != null && supports(block.blockType())) {
            String v = block.voiceName();
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return null;
    }

    @Override
    public List<FormRubricCriterionDto> getEvaluationRubric(FormActiveBlockDto block) {
        if (block != null && supports(block.blockType()) && block.evaluationRubric() != null) {
            return block.evaluationRubric();
        }
        return Collections.emptyList();
    }
}
