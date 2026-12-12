package com.reForm.backend.ai.strategy.block;

import com.reForm.backend.form.dto.FormActiveBlockDto;
import com.reForm.backend.form.dto.FormRubricCriterionDto;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class StaticBlockExecutionStrategy implements IBlockExecutionStrategy {

    @Override
    public boolean supports(String blockType) {
        return "STATIC".equalsIgnoreCase(blockType);
    }

    @Override
    public String compileGoalSection(FormActiveBlockDto block) {
        return "";
    }

    @Override
    public List<Map<String, Object>> filterAllowedTools(FormActiveBlockDto block, List<Map<String, Object>> globalTools) {
        return globalTools != null ? globalTools : Collections.emptyList();
    }

    @Override
    public String resolveVoiceName(FormActiveBlockDto block) {
        return null;
    }

    @Override
    public List<FormRubricCriterionDto> getEvaluationRubric(FormActiveBlockDto block) {
        return Collections.emptyList();
    }
}
