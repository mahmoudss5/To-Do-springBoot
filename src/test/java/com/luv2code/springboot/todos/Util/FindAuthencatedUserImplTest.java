package com.luv2code.springboot.todos.Util;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FindAuthencatedUserImpl Tests")
class FindAuthencatedUserImplTest {

    @InjectMocks
    private FindAuthencatedUserImpl findAuthenticatedUser;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john@test.com");
        testUser.setPassword("password");
        testUser.setAuthorities(List.of(new Authority("ROLE_USER")));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should return authenticated user successfully")
    void getAuthenicatedUser_WhenAuthenticated_ShouldReturnUser() {
        // Given
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                testUser, null, testUser.getAuthorities());
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // When
        User result = findAuthenticatedUser.getAuthenicatedUser();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("john@test.com");
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
    }

    @Test
    @DisplayName("Should throw exception when authentication is null")
    void getAuthenicatedUser_WhenAuthenticationIsNull_ShouldThrowException() {
        // Given
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // When/Then
        assertThatThrownBy(() -> findAuthenticatedUser.getAuthenicatedUser())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("You are not authorized to perform this action");
    }

    @Test
    @DisplayName("Should throw exception when user is not authenticated")
    void getAuthenicatedUser_WhenNotAuthenticated_ShouldThrowException() {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(false);
        
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // When/Then
        assertThatThrownBy(() -> findAuthenticatedUser.getAuthenicatedUser())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("You are not authorized to perform this action");
    }

    @Test
    @DisplayName("Should throw exception when principal is anonymous user")
    void getAuthenicatedUser_WhenAnonymousUser_ShouldThrowException() {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("anonymousUser");
        
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // When/Then
        assertThatThrownBy(() -> findAuthenticatedUser.getAuthenicatedUser())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("You are not authorized to perform this action");
    }

    @Test
    @DisplayName("Should return user with correct authorities")
    void getAuthenicatedUser_ShouldReturnUserWithAuthorities() {
        // Given
        User adminUser = new User();
        adminUser.setId(2L);
        adminUser.setEmail("admin@test.com");
        adminUser.setAuthorities(List.of(
                new Authority("ROLE_ADMIN"),
                new Authority("ROLE_USER")
        ));

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                adminUser, null, adminUser.getAuthorities());
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // When
        User result = findAuthenticatedUser.getAuthenicatedUser();

        // Then
        assertThat(result.getAuthorities()).hasSize(2);
    }

    @Test
    @DisplayName("Should handle different authenticated users")
    void getAuthenicatedUser_WithDifferentUsers_ShouldReturnCorrectUser() {
        // Given
        User anotherUser = new User();
        anotherUser.setId(3L);
        anotherUser.setFirstName("Jane");
        anotherUser.setLastName("Smith");
        anotherUser.setEmail("jane@test.com");
        anotherUser.setAuthorities(List.of(new Authority("ROLE_EMPLOYEE")));

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                anotherUser, null, anotherUser.getAuthorities());
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // When
        User result = findAuthenticatedUser.getAuthenicatedUser();

        // Then
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getEmail()).isEqualTo("jane@test.com");
        assertThat(result.getFirstName()).isEqualTo("Jane");
    }
}
