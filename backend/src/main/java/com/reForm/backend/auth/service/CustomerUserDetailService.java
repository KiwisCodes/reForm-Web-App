package com.reForm.backend.auth.service;

import com.reForm.backend.user.dto.UserAuthDto;
import com.reForm.backend.user.port.IUserAuthPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerUserDetailService implements UserDetailsService {

    private final IUserAuthPort userAuthPort;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email.toLowerCase();
        UserAuthDto user = userAuthPort.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Could not find user with email: " + normalizedEmail));
        return new CustomerUserDetails(user);
    }
}
