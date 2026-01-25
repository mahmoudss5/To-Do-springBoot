package com.luv2code.springboot.todos.Controllers;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminController Tests")
class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminService adminService;

    @InjectMocks
    private AdminController adminController;

    private UserRespnose adminUserResponse;
    private UserRespnose regularUserResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminController).build();

        adminUserResponse = new UserRespnose(
                1L,
                "Admin User",
                "admin@test.com",
                List.of(new Authority("ROLE_ADMIN"))
        );

        regularUserResponse = new UserRespnose(
                2L,
                "Regular User",
                "regular@test.com",
                List.of(new Authority("ROLE_EMPLOYEE"))
        );
    }

    @Test
    @DisplayName("Should get all users successfully")
    void getAllUsers_ShouldReturnUserList() throws Exception {
        // Given
        when(adminService.getAllUsers()).thenReturn(Arrays.asList(adminUserResponse, regularUserResponse));

        // When/Then
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fullName").value("Admin User"))
                .andExpect(jsonPath("$[0].email").value("admin@test.com"))
                .andExpect(jsonPath("$[1].fullName").value("Regular User"))
                .andExpect(jsonPath("$[1].email").value("regular@test.com"));

        verify(adminService).getAllUsers();
    }

    @Test
    @DisplayName("Should return empty list when no users")
    void getAllUsers_WhenNoUsers_ShouldReturnEmptyList() throws Exception {
        // Given
        when(adminService.getAllUsers()).thenReturn(Collections.emptyList());

        // When/Then
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Should promote user to admin successfully")
    void promoteToAdmin_ShouldReturnPromotedUser() throws Exception {
        // Given
        UserRespnose promotedUser = new UserRespnose(
                2L,
                "Regular User",
                "regular@test.com",
                List.of(new Authority("ROLE_EMPLOYEE"), new Authority("ROLE_ADMIN"))
        );
        when(adminService.promoteToAdmin(2L)).thenReturn(promotedUser);

        // When/Then
        mockMvc.perform(patch("/api/admin/users/2/promote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.fullName").value("Regular User"))
                .andExpect(jsonPath("$.authorities.length()").value(2));

        verify(adminService).promoteToAdmin(2L);
    }

    @Test
    @DisplayName("Should delete non-admin user successfully")
    void deleteNonAdminUser_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(adminService).deleteNonAdminUser(2L);

        // When/Then
        mockMvc.perform(delete("/api/admin/users/2"))
                .andExpect(status().isNoContent());

        verify(adminService).deleteNonAdminUser(2L);
    }

    @Test
    @DisplayName("Should call promote with correct user ID")
    void promoteToAdmin_ShouldCallServiceWithCorrectId() throws Exception {
        // Given
        when(adminService.promoteToAdmin(5L)).thenReturn(regularUserResponse);

        // When
        mockMvc.perform(patch("/api/admin/users/5/promote"));

        // Then
        verify(adminService).promoteToAdmin(5L);
    }

    @Test
    @DisplayName("Should call delete with correct user ID")
    void deleteNonAdminUser_ShouldCallServiceWithCorrectId() throws Exception {
        // Given
        doNothing().when(adminService).deleteNonAdminUser(10L);

        // When
        mockMvc.perform(delete("/api/admin/users/10"));

        // Then
        verify(adminService).deleteNonAdminUser(10L);
    }

    @Test
    @DisplayName("Should return users with all fields populated")
    void getAllUsers_ShouldReturnCompleteUserData() throws Exception {
        // Given
        UserRespnose completeUser = new UserRespnose(
                3L,
                "Complete User",
                "complete@test.com",
                List.of(new Authority("ROLE_ADMIN"), new Authority("ROLE_EMPLOYEE"))
        );
        when(adminService.getAllUsers()).thenReturn(List.of(completeUser));

        // When/Then
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].fullName").value("Complete User"))
                .andExpect(jsonPath("$[0].email").value("complete@test.com"))
                .andExpect(jsonPath("$[0].authorities").isArray())
                .andExpect(jsonPath("$[0].authorities.length()").value(2));
    }
}
