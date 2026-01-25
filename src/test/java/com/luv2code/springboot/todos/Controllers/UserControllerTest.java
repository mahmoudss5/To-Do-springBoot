package com.luv2code.springboot.todos.Controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Request.PasswordUpdateRequest;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Service.UserService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserController Tests")
class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private ObjectMapper objectMapper;
    private UserRespnose testUserResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();

        testUserResponse = new UserRespnose(
                1L,
                "John Doe",
                "john@test.com",
                List.of(new Authority("ROLE_USER"))
        );
    }

    @Test
    @DisplayName("Should get user info successfully")
    void getUser_ShouldReturnUserInfo() throws Exception {
        // Given
        when(userService.getUserInfo()).thenReturn(testUserResponse);

        // When/Then
        mockMvc.perform(get("/api/users/user/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@test.com"));

        verify(userService).getUserInfo();
    }

    @Test
    @DisplayName("Should delete user successfully")
    void deleteUser_ShouldReturnOk() throws Exception {
        // Given
        doNothing().when(userService).deleteUser();

        // When/Then
        mockMvc.perform(delete("/api/users"))
                .andExpect(status().isOk());

        verify(userService).deleteUser();
    }

    @Test
    @DisplayName("Should update password successfully")
    void passwordUpdate_ShouldReturnOk() throws Exception {
        // Given
        PasswordUpdateRequest request = new PasswordUpdateRequest("oldPass123", "newPass123", "newPass123");
        doNothing().when(userService).updatepassword(any(PasswordUpdateRequest.class));

        // When/Then
        mockMvc.perform(put("/api/users/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(userService).updatepassword(any(PasswordUpdateRequest.class));
    }

    @Test
    @DisplayName("Should return user with authorities")
    void getUser_ShouldReturnUserWithAuthorities() throws Exception {
        // Given
        UserRespnose userWithMultipleRoles = new UserRespnose(
                2L,
                "Admin User",
                "admin@test.com",
                List.of(new Authority("ROLE_ADMIN"), new Authority("ROLE_USER"))
        );
        when(userService.getUserInfo()).thenReturn(userWithMultipleRoles);

        // When/Then
        mockMvc.perform(get("/api/users/user/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.fullName").value("Admin User"))
                .andExpect(jsonPath("$.authorities").isArray())
                .andExpect(jsonPath("$.authorities.length()").value(2));
    }

    @Test
    @DisplayName("Should call delete user service method")
    void deleteUser_ShouldCallServiceMethod() throws Exception {
        // Given
        doNothing().when(userService).deleteUser();

        // When
        mockMvc.perform(delete("/api/users"));

        // Then
        verify(userService, times(1)).deleteUser();
    }

    @Test
    @DisplayName("Should pass password update request to service")
    void passwordUpdate_ShouldPassRequestToService() throws Exception {
        // Given
        PasswordUpdateRequest request = new PasswordUpdateRequest("old123", "new12345", "new12345");
        doNothing().when(userService).updatepassword(any(PasswordUpdateRequest.class));

        // When
        mockMvc.perform(put("/api/users/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // Then
        verify(userService).updatepassword(any(PasswordUpdateRequest.class));
    }
}
