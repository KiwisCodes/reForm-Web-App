package com.reForm.backend.auth.security;

import com.reForm.backend.core.security.AuthenticatedUser;
import com.reForm.backend.user.port.IWorkspaceAccessPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component("workspaceSecurity")
@RequiredArgsConstructor
public class WorkspaceSecurity {

    private final IWorkspaceAccessPort workspaceAccessPort;

    public boolean isOwner(Authentication auth, UUID workspaceId) {
        return getCurrentUserId(auth)
                .map(currentUserId -> workspaceAccessPort.isOwner(workspaceId, currentUserId))
                .orElse(false);
    }

    public boolean isMember(Authentication auth, UUID workspaceId) {
        return getCurrentUserId(auth)
                .map(currentUserId -> workspaceAccessPort.isMember(workspaceId, currentUserId))
                .orElse(false);
    }

    public Optional<UUID> getCurrentUserId(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            return Optional.empty();
        }
        return Optional.of(user.getId());
    }
}
