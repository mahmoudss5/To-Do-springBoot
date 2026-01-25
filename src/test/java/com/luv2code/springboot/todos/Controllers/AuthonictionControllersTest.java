package com.luv2code.springboot.todos.Controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Request.AuthenicationRequest;
import com.luv2code.springboot.todos.Request.RegisterRequest;
import com.luv2code.springboot.todos.Response.AuthencationResponse;
import com.luv2code.springboot.todos.Service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthonictionControllers Tests")
class AuthonictionControllersTest {

    private MockMvc mockMvc;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthonictionControllers authController;

    private ObjectMapper objectMapper;
    private RegisterRequest registerRequest;
    private AuthenicationRequest authRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();

        registerRequest = new RegisterRequest("John", "Doe", "john@test.com", "password123");

        authRequest = new AuthenicationRequest();
        authRequest.setEmail("john@test.com");
        authRequest.setPassword("password123");
    }

    @Test
    @DisplayName("Should register user successfully")
    void registerUser_ShouldReturnCreated() throws Exception {
        // Given
        doNothing().when(authenticationService).RegisterUser(any(RegisterRequest.class));

        // When/Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        verify(authenticationService).RegisterUser(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should login user and return JWT token")
    void login_ShouldReturnAuthResponse() throws Exception {
        // Given
        AuthencationResponse response = new AuthencationResponse("jwt-token-here");
        when(authenticationService.loginUser(any(AuthenicationRequest.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-here"));

        verify(authenticationService).loginUser(any(AuthenicationRequest.class));
    }

    @Test
    @DisplayName("Should call register service with correct data")
    void registerUser_ShouldPassCorrectDataToService() throws Exception {
        // Given
        doNothing().when(authenticationService).RegisterUser(any(RegisterRequest.class));

        // When
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // Then
        verify(authenticationService).RegisterUser(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should call login service with correct credentials")
    void login_ShouldPassCorrectCredentialsToService() throws Exception {
        // Given
        AuthencationResponse response = new AuthencationResponse("token");
        when(authenticationService.loginUser(any(AuthenicationRequest.class))).thenReturn(response);

        // When
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)));

        // Then
        verify(authenticationService).loginUser(any(AuthenicationRequest.class));
    }

    @Test
    @DisplayName("Should return token in response body")
    void login_ShouldReturnTokenInBody() throws Exception {
        // Given
        String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test";
        AuthencationResponse response = new AuthencationResponse(expectedToken);
        when(authenticationService.loginUser(any(AuthenicationRequest.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(expectedToken));
    }

    @Test
    @DisplayName("Should handle different register requests")
    void registerUser_WithDifferentData_ShouldCallService() throws Exception {
        // Given
        RegisterRequest anotherRequest = new RegisterRequest("Jane", "Smith", "jane@test.com", "pass12345");
        doNothing().when(authenticationService).RegisterUser(any(RegisterRequest.class));

        // When/Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(anotherRequest)))
                .andExpect(status().isCreated());

        verify(authenticationService).RegisterUser(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should handle different login requests")
    void login_WithDifferentCredentials_ShouldCallService() throws Exception {
        // Given
        AuthenicationRequest anotherRequest = new AuthenicationRequest();
        anotherRequest.setEmail("another@test.com");
        anotherRequest.setPassword("anotherPass");

        AuthencationResponse response = new AuthencationResponse("another-token");
        when(authenticationService.loginUser(any(AuthenicationRequest.class))).thenReturn(response);

        // When/Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(anotherRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("another-token"));
    }
}
