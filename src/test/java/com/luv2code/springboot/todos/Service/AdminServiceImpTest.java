package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Util.FindAutenctaeUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminServiceImp Tests")
class AdminServiceImpTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FindAutenctaeUser findAutenctaeUser;

    @InjectMocks
    private AdminServiceImp adminService;

    private User adminUser;
    private User regularUser;
    private User anotherRegularUser;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@test.com");
        adminUser.setAuthorities(List.of(new Authority("ROLE_ADMIN")));

        regularUser = new User();
        regularUser.setId(2L);
        regularUser.setFirstName("Regular");
        regularUser.setLastName("User");
        regularUser.setEmail("regular@test.com");
        regularUser.setAuthorities(new ArrayList<>(List.of(new Authority("ROLE_EMPLOYEE"))));

        anotherRegularUser = new User();
        anotherRegularUser.setId(3L);
        anotherRegularUser.setFirstName("Another");
        anotherRegularUser.setLastName("User");
        anotherRegularUser.setEmail("another@test.com");
        anotherRegularUser.setAuthorities(new ArrayList<>(List.of(new Authority("ROLE_EMPLOYEE"))));
    }

    @Test
    @DisplayName("Should get all users when admin")
    void getAllUsers_WhenAdmin_ShouldReturnAllUsers() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findAll()).thenReturn(Arrays.asList(adminUser, regularUser, anotherRegularUser));

        // When
        List<UserRespnose> users = adminService.getAllUsers();

        // Then
        assertThat(users).hasSize(3);
        assertThat(users.get(0).getFullName()).isEqualTo("Admin User");
        assertThat(users.get(1).getFullName()).isEqualTo("Regular User");
        assertThat(users.get(2).getFullName()).isEqualTo("Another User");
    }

    @Test
    @DisplayName("Should throw exception when non-admin tries to get all users")
    void getAllUsers_WhenNotAdmin_ShouldThrowAccessDeniedException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);

        // When/Then
        assertThatThrownBy(() -> adminService.getAllUsers())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only administrators can perform this action");

        verify(userRepository, never()).findAll();
    }

    @Test
    @DisplayName("Should promote user to admin successfully")
    void promoteToAdmin_WhenValidUser_ShouldAddAdminRole() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findById(2L)).thenReturn(Optional.of(regularUser));
        when(userRepository.save(any(User.class))).thenReturn(regularUser);

        // When
        UserRespnose response = adminService.promoteToAdmin(2L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getFullName()).isEqualTo("Regular User");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when promoting non-existent user")
    void promoteToAdmin_WhenUserNotFound_ShouldThrowException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> adminService.promoteToAdmin(999L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User not found");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when user is already admin")
    void promoteToAdmin_WhenAlreadyAdmin_ShouldThrowException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        // When/Then
        assertThatThrownBy(() -> adminService.promoteToAdmin(1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User is already an administrator");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when non-admin tries to promote")
    void promoteToAdmin_WhenNotAdmin_ShouldThrowAccessDeniedException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);

        // When/Then
        assertThatThrownBy(() -> adminService.promoteToAdmin(3L))
                .isInstanceOf(AccessDeniedException.class);

        verify(userRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Should delete non-admin user successfully")
    void deleteNonAdminUser_WhenValidNonAdmin_ShouldDelete() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findById(2L)).thenReturn(Optional.of(regularUser));

        // When
        adminService.deleteNonAdminUser(2L);

        // Then
        verify(userRepository).delete(regularUser);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent user")
    void deleteNonAdminUser_WhenUserNotFound_ShouldThrowException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> adminService.deleteNonAdminUser(999L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User not found");

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when trying to delete admin user")
    void deleteNonAdminUser_WhenUserIsAdmin_ShouldThrowException() {
        // Given
        User anotherAdmin = new User();
        anotherAdmin.setId(4L);
        anotherAdmin.setFirstName("Another");
        anotherAdmin.setLastName("Admin");
        anotherAdmin.setAuthorities(List.of(new Authority("ROLE_ADMIN")));

        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findById(4L)).thenReturn(Optional.of(anotherAdmin));

        // When/Then
        assertThatThrownBy(() -> adminService.deleteNonAdminUser(4L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Cannot delete an administrator");

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when non-admin tries to delete user")
    void deleteNonAdminUser_WhenNotAdmin_ShouldThrowAccessDeniedException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);

        // When/Then
        assertThatThrownBy(() -> adminService.deleteNonAdminUser(3L))
                .isInstanceOf(AccessDeniedException.class);

        verify(userRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Should return empty list when no users exist")
    void getAllUsers_WhenNoUsers_ShouldReturnEmptyList() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findAll()).thenReturn(List.of());

        // When
        List<UserRespnose> users = adminService.getAllUsers();

        // Then
        assertThat(users).isEmpty();
    }

    @Test
    @DisplayName("Should include authorities in user response")
    void getAllUsers_ShouldIncludeAuthorities() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.findAll()).thenReturn(List.of(adminUser));

        // When
        List<UserRespnose> users = adminService.getAllUsers();

        // Then
        assertThat(users.get(0).getAuthorities()).isNotEmpty();
        assertThat(users.get(0).getAuthorities().get(0).getAuthority()).isEqualTo("ROLE_ADMIN");
    }
}
