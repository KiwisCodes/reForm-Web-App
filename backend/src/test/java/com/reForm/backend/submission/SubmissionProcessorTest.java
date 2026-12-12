package com.reForm.backend.submission;

import com.reForm.backend.core.exception.ResourceNotAccessedException;
import com.reForm.backend.core.exception.ResourceNotFoundException;
import com.reForm.backend.form.dto.BlockValidationRule;
import com.reForm.backend.form.dto.FormStatus;
import com.reForm.backend.form.dto.FormSubmissionDto;
import com.reForm.backend.form.port.IFormQueryPort;
import com.reForm.backend.submission.dto.SubmissionDetailDto;
import com.reForm.backend.submission.dto.SubmissionResponseDto;
import com.reForm.backend.submission.entity.Submission;
import com.reForm.backend.submission.mapper.SubmissionMapper;
import com.reForm.backend.submission.repository.SubmissionRepository;
import com.reForm.backend.submission.service.SubmissionProcessorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class SubmissionProcessorTest {

    private SubmissionRepository submissionRepository;
    private IFormQueryPort queryService;
    private SubmissionMapper submissionMapper;
    private SubmissionProcessorImpl processor;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        submissionRepository = Mockito.mock(SubmissionRepository.class);
        queryService = Mockito.mock(IFormQueryPort.class);
        submissionMapper = Mockito.mock(SubmissionMapper.class);
        objectMapper = new ObjectMapper();

        processor = new SubmissionProcessorImpl(
                submissionRepository,
                queryService,
                submissionMapper
        );
    }

    @Test
    @DisplayName("saveSubmission should save answers and return response DTO when form is PUBLISHED")
    void testSaveSubmissionSuccess() throws Exception {
        UUID formId = UUID.randomUUID();
        JsonNode answers = objectMapper.readTree("{\"full_name\":\"John Doe\"}");
        String userAgent = "Mozilla/5.0";

        FormSubmissionDto formDto = new FormSubmissionDto(
                FormStatus.PUBLISHED,
                List.of()
        );
        when(queryService.fetchForm(formId)).thenReturn(formDto);

        Submission savedEntity = new Submission();
        savedEntity.setFormId(formId);
        savedEntity.setAnswers(answers);
        savedEntity.setUserAgent(userAgent);
        when(submissionRepository.save(any(Submission.class))).thenReturn(savedEntity);
        when(submissionMapper.toResponseDto(savedEntity)).thenReturn(new SubmissionResponseDto("Submission was successfully saved!", savedEntity.getId()));

        SubmissionResponseDto result = processor.saveSubmission(formId, answers, userAgent);

        assertThat(result).isNotNull();
        assertThat(result.message()).isEqualTo("Submission was successfully saved!");
        verify(submissionRepository).save(any(Submission.class));
    }

    @Test
    @DisplayName("saveAiSubmission should save both answers and full transcript into Submission entity")
    void testSaveAiSubmissionWithTranscript() throws Exception {
        UUID formId = UUID.randomUUID();
        JsonNode answers = objectMapper.readTree("{\"role\":\"Backend Developer\"}");
        JsonNode transcript = objectMapper.readTree("[{\"role\":\"user\",\"text\":\"I code in Java\"},{\"role\":\"ai\",\"text\":\"Great!\"}]");
        String userAgent = "VoiceClient/1.0";

        FormSubmissionDto formDto = new FormSubmissionDto(
                FormStatus.PUBLISHED,
                List.of()
        );
        when(queryService.fetchForm(formId)).thenReturn(formDto);

        ArgumentCaptor<Submission> captor = ArgumentCaptor.forClass(Submission.class);
        Submission savedEntity = new Submission();
        savedEntity.setFormId(formId);
        when(submissionRepository.save(captor.capture())).thenReturn(savedEntity);
        when(submissionMapper.toResponseDto(savedEntity)).thenReturn(new SubmissionResponseDto("Submission was successfully saved!", savedEntity.getId()));

        SubmissionResponseDto result = processor.saveAiSubmission(formId, answers, transcript, userAgent);

        assertThat(result).isNotNull();
        Submission captured = captor.getValue();
        assertThat(captured.getFormId()).isEqualTo(formId);
        assertThat(captured.getAnswers()).isEqualTo(answers);
        assertThat(captured.getTranscript()).isEqualTo(transcript);
        assertThat(captured.getUserAgent()).isEqualTo(userAgent);
    }

    @Test
    @DisplayName("saveSubmission should throw ResourceNotAccessedException if form is DRAFT")
    void testSaveSubmissionFailsOnDraft() throws Exception {
        UUID formId = UUID.randomUUID();
        JsonNode answers = objectMapper.readTree("{\"full_name\":\"John Doe\"}");

        FormSubmissionDto formDto = new FormSubmissionDto(
                FormStatus.DRAFT,
                List.of()
        );
        when(queryService.fetchForm(formId)).thenReturn(formDto);

        assertThatThrownBy(() -> processor.saveSubmission(formId, answers, "Agent"))
                .isInstanceOf(ResourceNotAccessedException.class)
                .hasMessageContaining("not published");
    }

    @Test
    @DisplayName("getSubmissionsForForm should return paginated SubmissionDetailDto when workspace matches")
    void testGetSubmissionsForFormSuccess() throws Exception {
        UUID formId = UUID.randomUUID();
        UUID workspaceId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        doNothing().when(queryService).verifyFormInWorkspace(formId, workspaceId);

        Submission sub1 = new Submission();
        sub1.setId(UUID.randomUUID());
        sub1.setFormId(formId);
        sub1.setAnswers(objectMapper.readTree("{\"name\":\"Alice\"}"));
        sub1.setUserAgent("Browser");

        Page<Submission> pageResult = new PageImpl<>(List.of(sub1), pageable, 1);
        when(submissionRepository.findByFormIdOrderByCreatedAtDesc(formId, pageable)).thenReturn(pageResult);

        SubmissionDetailDto detailDto = new SubmissionDetailDto(
                sub1.getId(),
                formId,
                sub1.getAnswers(),
                null,
                "Browser",
                LocalDateTime.now()
        );
        when(submissionMapper.toDetailDto(sub1)).thenReturn(detailDto);

        Page<SubmissionDetailDto> result = processor.getSubmissionsForForm(formId, workspaceId, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).answers()).isEqualTo(sub1.getAnswers());
    }

    @Test
    @DisplayName("getSubmissionsForForm should throw ResourceNotFoundException if workspace does not own the form")
    void testGetSubmissionsForFormWorkspaceMismatch() {
        UUID formId = UUID.randomUUID();
        UUID workspaceId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        doThrow(new ResourceNotFoundException("Form " + formId + " not found in workspace " + workspaceId))
                .when(queryService).verifyFormInWorkspace(formId, workspaceId);

        assertThatThrownBy(() -> processor.getSubmissionsForForm(formId, workspaceId, pageable))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found in workspace");
    }
}
