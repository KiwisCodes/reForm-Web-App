package com.reForm.backend.form.port;

import java.util.Optional;
import java.util.UUID;

/**
 * Port exposing form authorization metadata without leaking Form entities or FormRepository.
 */
public interface IFormAccessPort {

    Optional<UUID> findWorkspaceId(UUID formId);

    boolean isCreator(UUID formId, UUID userId);
}
