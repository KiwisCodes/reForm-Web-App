package com.reForm.backend.user.port;

import java.util.UUID;

/**
 * Port exposing workspace ownership/membership checks without leaking WorkspaceRepository.
 */
public interface IWorkspaceAccessPort {

    boolean isOwner(UUID workspaceId, UUID userId);

    boolean isMember(UUID workspaceId, UUID userId);
}
