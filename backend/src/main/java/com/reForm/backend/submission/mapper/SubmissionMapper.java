package com.reForm.backend.submission.mapper;

import com.reForm.backend.submission.dto.SubmissionDetailDto;
import com.reForm.backend.submission.dto.SubmissionResponseDto;
import com.reForm.backend.submission.entity.Submission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * SUBMISSION MAPPER (MapStruct)
 * 
 * Maps between Submission JPA entities and DTOs:
 * - toResponseDto: Receipt DTO for public respondents.
 * - toDetailDto: Full submission record for form creators.
 * - toDetailDtoList: Batch list conversion for dashboard view.
 */
@Mapper(componentModel = "spring")
public interface SubmissionMapper {

    @Mapping(target = "message", constant = "Submission was successfully saved!")
    SubmissionResponseDto toResponseDto(Submission submission);

    SubmissionDetailDto toDetailDto(Submission submission);

    List<SubmissionDetailDto> toDetailDtoList(List<Submission> submissions);
}
