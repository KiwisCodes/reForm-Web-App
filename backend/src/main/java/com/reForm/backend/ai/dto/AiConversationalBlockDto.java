package com.reForm.backend.ai.dto;

import com.reForm.backend.form.dto.FormConversationalGoalDto;
import com.reForm.backend.form.dto.FormRubricCriterionDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AiConversationalBlockDto extends AiBlockDto {

    private String prompt;
    private String persona;
    private String voiceName;
    private Integer maxQuestions;
    private List<FormConversationalGoalDto> goals;
    private List<String> allowedToolNames;
    private Integer maxTurnCount;
    private List<FormRubricCriterionDto> evaluationRubric;
}
