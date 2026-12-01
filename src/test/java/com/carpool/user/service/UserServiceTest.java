package com.carpool.user.service;

import com.carpool.common.exception.ConflictException;
import com.carpool.security.jwt.JwtTokenProvider;
import com.carpool.user.dto.AuthResponse;
import com.carpool.user.dto.LoginRequest;
import com.carpool.user.dto.RegisterRequest;
import com.carpool.user.dto.UserProfileResponse;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuthenticationManager authenticationManager;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        jwtTokenProvider = Mockito.mock(JwtTokenProvider.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);

        userService = new UserService(
                userRepository,
                passwordEncoder,
                jwtTokenProvider,
                authenticationManager
        );
    }

    @Test
    @DisplayName("Register should hash password, persist user, and return JWT token")
    void register_Success() {
        RegisterRequest request = new RegisterRequest(
                "rohan@example.com",
                "plainPassword123",
                "Rohan Sharma",
                "9876543210",
                Role.DRIVER
        );

        when(userRepository.existsByEmail("rohan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword123")).thenReturn("hashedPasswordXYZ");

        User savedUser = new User(
                "rohan@example.com",
                "hashedPasswordXYZ",
                "Rohan Sharma",
                "9876543210",
                Role.DRIVER
        );
        savedUser.setId(1L);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtTokenProvider.generateToken(eq("rohan@example.com"), eq(1L))).thenReturn("mock-jwt-token");

        AuthResponse response = userService.register(request);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(1L, response.getUserId());
        assertEquals("rohan@example.com", response.getEmail());
        assertEquals(Role.DRIVER, response.getRole());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("hashedPasswordXYZ", userCaptor.getValue().getPassword());
    }

    @Test
    @DisplayName("Register should throw ConflictException if email is already registered")
    void register_DuplicateEmail_ThrowsConflict() {
        RegisterRequest request = new RegisterRequest(
                "existing@example.com",
                "password123",
                "Existing User",
                "1234567890",
                Role.RIDER
        );

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> userService.register(request));
        assertEquals("Email is already registered: existing@example.com", ex.getMessage());
    }

    @Test
    @DisplayName("Login should authenticate credentials and return JWT token")
    void login_Success() {
        LoginRequest request = new LoginRequest("rohan@example.com", "password123");

        User user = new User(
                "rohan@example.com",
                "hashedPassword",
                "Rohan Sharma",
                "9876543210",
                Role.DRIVER
        );
        user.setId(1L);

        when(userRepository.findByEmail("rohan@example.com")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken("rohan@example.com", 1L)).thenReturn("mock-login-jwt");

        AuthResponse response = userService.login(request);

        assertNotNull(response);
        assertEquals("mock-login-jwt", response.getAccessToken());
        assertEquals(1L, response.getUserId());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("Login should propagate BadCredentialsException if authentication fails")
    void login_InvalidCredentials_ThrowsException() {
        LoginRequest request = new LoginRequest("rohan@example.com", "wrongPassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> userService.login(request));
    }

    @Test
    @DisplayName("getCurrentUserProfile should return profile DTO without exposing password")
    void getCurrentUserProfile_Success() {
        User user = new User("amit@example.com", "secret", "Amit Verma", "9998887776", Role.RIDER);
        user.setId(2L);
        user.setAverageRating(4.9);
        user.setReliabilityScore(98.5);

        when(userRepository.findByEmail("amit@example.com")).thenReturn(Optional.of(user));

        UserProfileResponse profile = userService.getCurrentUserProfile("amit@example.com");

        assertNotNull(profile);
        assertEquals(2L, profile.getId());
        assertEquals("amit@example.com", profile.getEmail());
        assertEquals("Amit Verma", profile.getFullName());
        assertEquals(4.9, profile.getAverageRating());
        assertEquals(98.5, profile.getReliabilityScore());
    }
}

