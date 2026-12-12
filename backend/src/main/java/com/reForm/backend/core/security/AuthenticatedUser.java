package com.reForm.backend.core.security;

import java.util.UUID;

/**
 * Module-neutral contract for the authenticated user principal stored in Spring SecurityContext.
 * Allows domain modules (form, user) to read the caller's UUID without depending on auth internals.
 */
public interface AuthenticatedUser {

    UUID getId();
}
