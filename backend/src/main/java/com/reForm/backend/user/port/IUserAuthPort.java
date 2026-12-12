package com.reForm.backend.user.port;

import com.reForm.backend.user.dto.UserAuthDto;

import java.util.Optional;

/**
 * Port exposing user credential lookup for authentication without leaking User entities or repositories.
 */
public interface IUserAuthPort {

    Optional<UserAuthDto> findByEmail(String normalizedEmail);
}
