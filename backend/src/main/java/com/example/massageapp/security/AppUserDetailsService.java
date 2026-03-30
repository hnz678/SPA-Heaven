package com.example.massageapp.security;

import com.example.massageapp.common.ResourceNotFoundException;
import com.example.massageapp.user.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public AppUserPrincipal loadUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .map(AppUserPrincipal::new)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
