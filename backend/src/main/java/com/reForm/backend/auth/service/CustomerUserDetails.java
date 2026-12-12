package com.reForm.backend.auth.service;

import com.reForm.backend.core.security.AuthenticatedUser;
import com.reForm.backend.user.dto.UserAuthDto;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

// Wraps the user module's UserAuthDto projection as a Spring Security UserDetails + AuthenticatedUser.
public class CustomerUserDetails implements UserDetails, AuthenticatedUser {
    private final UserAuthDto user;

    public CustomerUserDetails(UserAuthDto user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = "ROLE_" + user.role();
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return user.passwordHash();
    }

    @Override
    public String getUsername() {
        return user.email();
    }

    @Override
    public UUID getId() {
        return user.id();
    }
}
