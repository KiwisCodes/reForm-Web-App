package com.reForm.backend.user.service;

import com.reForm.backend.user.dto.UserAuthDto;
import com.reForm.backend.user.port.IUserAuthPort;
import com.reForm.backend.user.port.IWorkspaceAccessPort;
import com.reForm.backend.user.repository.UserRepository;
import com.reForm.backend.user.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAuthAccessService implements IUserAuthPort, IWorkspaceAccessPort {

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;

    @Override
    public Optional<UserAuthDto> findByEmail(String normalizedEmail) {
        return userRepository.findByEmail(normalizedEmail)
                .map(user -> new UserAuthDto(
                        user.getId(),
                        user.getEmail(),
                        user.getPasswordHash(),
                        user.getRole().name()
                ));
    }

    @Override
    public boolean isOwner(UUID workspaceId, UUID userId) {
        return workspaceRepository.existsByIdAndOwnerId(workspaceId, userId);
    }

    @Override
    public boolean isMember(UUID workspaceId, UUID userId) {
        return workspaceRepository.existsByIdAndOwnerId(workspaceId, userId)
                || workspaceRepository.existsByIdAndMembersId(workspaceId, userId);
    }
}
