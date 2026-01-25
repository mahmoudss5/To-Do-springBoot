package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Request.AuthenicationRequest;
import com.luv2code.springboot.todos.Request.RegisterRequest;
import com.luv2code.springboot.todos.Response.AuthencationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationServiceImp Tests")
class AuthenticationServiceImpTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthenticationServiceImp authenticationService;

    private RegisterRequest registerRequest;
    private AuthenicationRequest authRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("John", "Doe", "john@test.com", "password123");

        authRequest = new AuthenicationRequest();
        authRequest.setEmail("john@test.com");
        authRequest.setPassword("password123");

        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john@test.com");
        testUser.setPassword("encodedPassword");
    }

    @Test
    @DisplayName("Should register new user successfully")
    void registerUser_ShouldSaveNewUser() throws Exception {
        // Given
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(userRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        authenticationService.RegisterUser(registerRequest);

        // Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getFirstName()).isEqualTo("John");
        assertThat(savedUser.getLastName()).isEqualTo("Doe");
        assertThat(savedUser.getEmail()).isEqualTo("john@test.com");
        assertThat(savedUser.getPassword()).isEqualTo("encodedPassword");
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void registerUser_WhenEmailExists_ShouldThrowException() {
        // Given
        when(userRepository.existsByEmail("john@test.com")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> authenticationService.RegisterUser(registerRequest))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Email is already in use");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should give admin role to first user")
    void registerUser_WhenFirstUser_ShouldHaveAdminRole() throws Exception {
        // Given
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(userRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        authenticationService.RegisterUser(registerRequest);

        // Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getAuthorities()).hasSize(2);
        assertThat(savedUser.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()))).isTrue();
        assertThat(savedUser.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_EMPLOYEE".equals(auth.getAuthority()))).isTrue();
    }

    @Test
    @DisplayName("Should not give admin role to non-first user")
    void registerUser_WhenNotFirstUser_ShouldNotHaveAdminRole() throws Exception {
        // Given
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(userRepository.count()).thenReturn(5L);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        authenticationService.RegisterUser(registerRequest);

        // Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getAuthorities()).hasSize(1);
        assertThat(savedUser.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()))).isFalse();
        assertThat(savedUser.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_EMPLOYEE".equals(auth.getAuthority()))).isTrue();
    }

    @Test
    @DisplayName("Should login user and return JWT token")
    void loginUser_ShouldReturnAuthResponse() throws Exception {
        // Given
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(testUser));
        when(jwtService.generateToken(any(HashMap.class), any(User.class))).thenReturn("jwt-token");

        // When
        AuthencationResponse response = authenticationService.loginUser(authRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("jwt-token");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(any(HashMap.class), eq(testUser));
    }

    @Test
    @DisplayName("Should throw exception when user not found during login")
    void loginUser_WhenUserNotFound_ShouldThrowException() {
        // Given
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> authenticationService.loginUser(authRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Should call authentication manager during login")
    void loginUser_ShouldAuthenticateWithManager() throws Exception {
        // Given
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(testUser));
        when(jwtService.generateToken(any(HashMap.class), any(User.class))).thenReturn("jwt-token");

        // When
        authenticationService.loginUser(authRequest);

        // Then
        ArgumentCaptor<UsernamePasswordAuthenticationToken> authCaptor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(authCaptor.capture());

        UsernamePasswordAuthenticationToken authToken = authCaptor.getValue();
        assertThat(authToken.getPrincipal()).isEqualTo("john@test.com");
        assertThat(authToken.getCredentials()).isEqualTo("password123");
    }

    @Test
    @DisplayName("Should encode password during registration")
    void registerUser_ShouldEncodePassword() throws Exception {
        // Given
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(userRepository.count()).thenReturn(1L);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        // When
        authenticationService.RegisterUser(registerRequest);

        // Then
        verify(passwordEncoder).encode("password123");
    }
}
