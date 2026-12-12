package com.reForm.backend.auth.security;

import com.reForm.backend.core.security.AuthenticatedUser;
import com.reForm.backend.form.port.IFormAccessPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component("formSecurity")
@RequiredArgsConstructor
public class FormSecurity {

    private final IFormAccessPort formAccessPort;
    private final WorkspaceSecurity workspaceSecurity;

    public boolean isMember(Authentication authentication, UUID formId) {
        return formAccessPort.findWorkspaceId(formId)
                .map(workspaceId -> workspaceSecurity.isMember(authentication, workspaceId))
                .orElse(false);
    }

    public boolean isOwner(Authentication authentication, UUID formId) {
        return formAccessPort.findWorkspaceId(formId)
                .map(workspaceId -> workspaceSecurity.isOwner(authentication, workspaceId))
                .orElse(false);
    }

    public boolean isCreator(Authentication authentication, UUID formId) {
        return isOwner(authentication, formId)
                || getCurrentUserId(authentication)
                .map(currentUserId -> formAccessPort.isCreator(formId, currentUserId))
                .orElse(false);
    }

    public Optional<UUID> getCurrentUserId(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            return Optional.empty();
        }
        return Optional.of(user.getId());
    }
}
