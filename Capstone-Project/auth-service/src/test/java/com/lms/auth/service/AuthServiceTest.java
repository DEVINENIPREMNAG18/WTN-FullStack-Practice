package com.lms.auth.service;

import com.lms.auth.dto.AuthResponse;
import com.lms.auth.dto.LoginRequest;
import com.lms.auth.dto.RegisterRequest;
import com.lms.auth.exception.DuplicateUserException;
import com.lms.auth.exception.InvalidCredentialsException;
import com.lms.auth.model.Role;
import com.lms.auth.model.UserCredential;
import com.lms.auth.repository.UserCredentialRepository;
import com.lms.auth.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserCredentialRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private UserCredential sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new UserCredential("Ananya Rao", "ananya@lms.edu", "encoded-pass", Role.INSTRUCTOR);
        sampleUser.setId(1L);
    }

    @Test
    void register_ShouldReturnAuthResponse_WhenEmailIsNew() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Ananya Rao");
        req.setEmail("ananya@lms.edu");
        req.setPassword("secret123");
        req.setRole(Role.INSTRUCTOR);

        when(repository.existsByEmail("ananya@lms.edu")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-pass");
        when(repository.save(any(UserCredential.class))).thenReturn(sampleUser);
        when(jwtService.generateToken(sampleUser)).thenReturn("mock-jwt-token");

        AuthResponse res = authService.register(req);

        assertEquals("mock-jwt-token", res.getToken());
        assertEquals("INSTRUCTOR", res.getRole());
        verify(repository, times(1)).save(any(UserCredential.class));
    }

    @Test
    void register_ShouldThrowDuplicateUserException_WhenEmailExists() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("ananya@lms.edu");

        when(repository.existsByEmail("ananya@lms.edu")).thenReturn(true);

        assertThrows(DuplicateUserException.class, () -> authService.register(req));
        verify(repository, never()).save(any());
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsValid() {
        LoginRequest req = new LoginRequest();
        req.setEmail("ananya@lms.edu");
        req.setPassword("secret123");

        when(repository.findByEmail("ananya@lms.edu")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("secret123", "encoded-pass")).thenReturn(true);
        when(jwtService.generateToken(sampleUser)).thenReturn("mock-jwt-token");

        AuthResponse res = authService.login(req);

        assertEquals("mock-jwt-token", res.getToken());
        assertEquals("ananya@lms.edu", res.getEmail());
    }

    @Test
    void login_ShouldThrowInvalidCredentials_WhenPasswordMismatch() {
        LoginRequest req = new LoginRequest();
        req.setEmail("ananya@lms.edu");
        req.setPassword("wrong-pass");

        when(repository.findByEmail("ananya@lms.edu")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrong-pass", "encoded-pass")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(req));
    }
}
