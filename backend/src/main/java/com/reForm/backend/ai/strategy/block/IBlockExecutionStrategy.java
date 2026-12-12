package com.reForm.backend.ai.strategy.block;

import com.reForm.backend.form.dto.FormActiveBlockDto;
import com.reForm.backend.form.dto.FormRubricCriterionDto;

import java.util.List;
import java.util.Map;

/**
 * BLOCK EXECUTION STRATEGY INTERFACE (Strategy Pattern)
 *
 * Encapsulates block-type-specific execution behavior over form.dto contracts.
 */
public interface IBlockExecutionStrategy {

    boolean supports(String blockType);

    String compileGoalSection(FormActiveBlockDto block);

    List<Map<String, Object>> filterAllowedTools(FormActiveBlockDto block, List<Map<String, Object>> globalTools);

    String resolveVoiceName(FormActiveBlockDto block);

    List<FormRubricCriterionDto> getEvaluationRubric(FormActiveBlockDto block);
}
