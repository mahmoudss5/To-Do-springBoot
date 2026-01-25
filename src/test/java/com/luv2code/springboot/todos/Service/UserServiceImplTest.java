package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Request.PasswordUpdateRequest;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Util.FindAutenctaeUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl Tests")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FindAutenctaeUser findAutenctaeUser;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User regularUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        regularUser = new User();
        regularUser.setId(1L);
        regularUser.setFirstName("John");
        regularUser.setLastName("Doe");
        regularUser.setEmail("john@test.com");
        regularUser.setPassword("encodedPassword");
        regularUser.setAuthorities(List.of(new Authority("ROLE_USER")));

        adminUser = new User();
        adminUser.setId(2L);
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@test.com");
        adminUser.setPassword("encodedPassword");
        adminUser.setAuthorities(List.of(new Authority("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Should get user info successfully")
    void getUserInfo_ShouldReturnUserResponse() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);

        // When
        UserRespnose response = userService.getUserInfo();

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFullName()).isEqualTo("John Doe");
        assertThat(response.getEmail()).isEqualTo("john@test.com");
        assertThat(response.getAuthorities()).hasSize(1);
    }

    @Test
    @DisplayName("Should delete regular user successfully")
    void deleteUser_WhenRegularUser_ShouldDelete() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);

        // When
        userService.deleteUser();

        // Then
        verify(userRepository).delete(regularUser);
    }

    @Test
    @DisplayName("Should not delete last admin user")
    void deleteUser_WhenLastAdmin_ShouldThrowException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.countAdminsUsers()).thenReturn(1L);

        // When/Then
        assertThatThrownBy(() -> userService.deleteUser())
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Cannot delete the last admin user");

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    @DisplayName("Should delete admin user when not the last admin")
    void deleteUser_WhenNotLastAdmin_ShouldDelete() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(adminUser);
        when(userRepository.countAdminsUsers()).thenReturn(2L);

        // When
        userService.deleteUser();

        // Then
        verify(userRepository).delete(adminUser);
    }

    @Test
    @DisplayName("Should update password successfully")
    void updatePassword_WhenValidRequest_ShouldUpdate() {
        // Given
        PasswordUpdateRequest request = new PasswordUpdateRequest("oldPass", "newPass123", "newPass123");
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPass123")).thenReturn("newEncodedPassword");

        // When
        userService.updatepassword(request);

        // Then
        verify(userRepository).save(regularUser);
        verify(passwordEncoder).encode("newPass123");
    }

    @Test
    @DisplayName("Should throw exception when old password is invalid")
    void updatePassword_WhenOldPasswordInvalid_ShouldThrowException() {
        // Given
        PasswordUpdateRequest request = new PasswordUpdateRequest("wrongOldPass", "newPass123", "newPass123");
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);
        when(passwordEncoder.matches("wrongOldPass", "encodedPassword")).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> userService.updatepassword(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Old password is not valid");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when new passwords do not match")
    void updatePassword_WhenPasswordsDoNotMatch_ShouldThrowException() {
        // Given
        PasswordUpdateRequest request = new PasswordUpdateRequest("oldPass", "newPass123", "differentPass");
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> userService.updatepassword(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("New password and confirm password do not match");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when new password equals old password")
    void updatePassword_WhenNewPasswordEqualsOld_ShouldThrowException() {
        // Given
        PasswordUpdateRequest request = new PasswordUpdateRequest("samePass", "samePass", "samePass");
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);
        when(passwordEncoder.matches("samePass", "encodedPassword")).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> userService.updatepassword(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("New password must be different from old password");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should correctly build full name")
    void getUserInfo_ShouldBuildCorrectFullName() {
        // Given
        regularUser.setFirstName("Jane");
        regularUser.setLastName("Smith");
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(regularUser);

        // When
        UserRespnose response = userService.getUserInfo();

        // Then
        assertThat(response.getFullName()).isEqualTo("Jane Smith");
    }

    @Test
    @DisplayName("Should return authorities in user response")
    void getUserInfo_ShouldIncludeAuthorities() {
        // Given
        User userWithMultipleRoles = new User();
        userWithMultipleRoles.setId(3L);
        userWithMultipleRoles.setFirstName("Multi");
        userWithMultipleRoles.setLastName("Role");
        userWithMultipleRoles.setEmail("multi@test.com");
        userWithMultipleRoles.setAuthorities(List.of(
                new Authority("ROLE_USER"),
                new Authority("ROLE_ADMIN")
        ));
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(userWithMultipleRoles);

        // When
        UserRespnose response = userService.getUserInfo();

        // Then
        assertThat(response.getAuthorities()).hasSize(2);
    }
}
