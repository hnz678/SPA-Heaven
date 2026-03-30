package com.example.massageapp.auth;

import com.example.massageapp.auth.dto.AuthResponse;
import com.example.massageapp.auth.dto.LoginRequest;
import com.example.massageapp.auth.dto.RegisterRequest;
import com.example.massageapp.common.BusinessRuleException;
import com.example.massageapp.security.AppUserPrincipal;
import com.example.massageapp.security.JwtService;
import com.example.massageapp.user.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserRepository userRepository,
                       ClientProfileRepository clientProfileRepository,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.clientProfileRepository = clientProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        AppUserPrincipal principal = userRepository.findByEmail(request.email())
                .map(AppUserPrincipal::new)
                .orElseThrow(() -> new BusinessRuleException("Invalid credentials"));
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, principal.id(), principal.fullName(), principal.role());
    }

    @Transactional
    public AuthResponse registerClient(RegisterRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new BusinessRuleException("Email already exists");
        }
        User user = new User();
        user.setEmail(request.email());
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CLIENT);
        userRepository.save(user);

        ClientProfile profile = new ClientProfile();
        profile.setUser(user);
        profile.setClientUuid(UUID.randomUUID().toString());
        profile.setPreferredTherapistGender(request.preferredTherapistGender());
        clientProfileRepository.save(profile);

        AppUserPrincipal principal = new AppUserPrincipal(user);
        return new AuthResponse(jwtService.generateToken(principal), user.getId(), user.getFullName(), user.getRole());
    }
}
