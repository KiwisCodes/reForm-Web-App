package com.reForm.backend.form.service;

import com.reForm.backend.core.exception.ResourceNotFoundException;
import com.reForm.backend.form.dto.BlockValidationRule;
import com.reForm.backend.form.dto.FormSubmissionDto;
import com.reForm.backend.form.entity.Form;
import com.reForm.backend.form.mapper.FormMapper;
import com.reForm.backend.form.port.IFormAccessPort;
import com.reForm.backend.form.port.IFormQueryPort;
import com.reForm.backend.form.repository.FormRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class FormQueryService implements IFormQueryPort, IFormAccessPort {

    private final FormRepository repository;
    private final FormMapper mapper;

    @Override
    public FormSubmissionDto fetchForm(UUID formId) {
        Form form = repository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found!"));
        List<BlockValidationRule> rules = mapper.toBlockValidationRule(form.getBlocks());
        return mapper.toFormSubmissionDto(form, rules);
    }

    @Override
    public UUID findFormIdBySlug(String slug) {
        return repository.findBySlug(slug)
                .map(Form::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Form does not exist"));
    }

    @Override
    public void verifyFormInWorkspace(UUID formId, UUID workspaceId) {
        repository.findByIdAndWorkspaceId(formId, workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Form " + formId + " not found in workspace " + workspaceId));
    }

    @Override
    public Optional<UUID> findWorkspaceId(UUID formId) {
        return repository.findById(formId).map(Form::getWorkspaceId);
    }

    @Override
    public boolean isCreator(UUID formId, UUID userId) {
        return Boolean.TRUE.equals(repository.existsByCreatorIdAndId(userId, formId));
    }
}
