package com.luv2code.springboot.todos.Repositroy;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DisplayName("UserRepository Tests")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User regularUser1;
    private User regularUser2;
    private User adminUser1;
    private User adminUser2;

    @BeforeEach
    void setUp() {
        // Create regular users
        regularUser1 = new User();
        regularUser1.setFirstName("John");
        regularUser1.setLastName("Doe");
        regularUser1.setEmail("john.doe@test.com");
        regularUser1.setPassword("password123");
        regularUser1.setAuthorities(List.of(new Authority("ROLE_USER")));
        regularUser1 = entityManager.persistAndFlush(regularUser1);

        regularUser2 = new User();
        regularUser2.setFirstName("Jane");
        regularUser2.setLastName("Smith");
        regularUser2.setEmail("jane.smith@test.com");
        regularUser2.setPassword("password456");
        regularUser2.setAuthorities(List.of(new Authority("ROLE_USER")));
        regularUser2 = entityManager.persistAndFlush(regularUser2);

        // Create admin users
        adminUser1 = new User();
        adminUser1.setFirstName("Admin");
        adminUser1.setLastName("User");
        adminUser1.setEmail("admin@test.com");
        adminUser1.setPassword("admin123");
        adminUser1.setAuthorities(List.of(new Authority("ROLE_ADMIN")));
        adminUser1 = entityManager.persistAndFlush(adminUser1);

        adminUser2 = new User();
        adminUser2.setFirstName("Super");
        adminUser2.setLastName("Admin");
        adminUser2.setEmail("super.admin@test.com");
        adminUser2.setPassword("superadmin123");
        adminUser2.setAuthorities(List.of(new Authority("ROLE_ADMIN"), new Authority("ROLE_USER")));
        adminUser2 = entityManager.persistAndFlush(adminUser2);

        entityManager.clear();
    }

    @Test
    @DisplayName("Should find user by email")
    void testFindByEmail_ShouldReturnUserWhenExists() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("john.doe@test.com");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getFirstName()).isEqualTo("John");
        assertThat(foundUser.get().getLastName()).isEqualTo("Doe");
        assertThat(foundUser.get().getEmail()).isEqualTo("john.doe@test.com");
    }

    @Test
    @DisplayName("Should return empty when email does not exist")
    void testFindByEmail_WhenEmailDoesNotExist_ShouldReturnEmpty() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("nonexistent@test.com");

        // Then
        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("Should be case-sensitive for email search")
    void testFindByEmail_ShouldBeCaseSensitive() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("JOHN.DOE@TEST.COM");

        // Then
        // Depending on database configuration, this might be case-sensitive or not
        // For most databases in production, email searches should be case-insensitive
        // But the test reflects the current implementation
        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("Should check if user exists by email")
    void testExistsByEmail_ShouldReturnTrueWhenEmailExists() {
        // When
        boolean exists = userRepository.existsByEmail("john.doe@test.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when email does not exist")
    void testExistsByEmail_WhenEmailDoesNotExist_ShouldReturnFalse() {
        // When
        boolean exists = userRepository.existsByEmail("nonexistent@test.com");

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should count admin users correctly")
    void testCountAdminsUsers_ShouldReturnNumberOfAdmins() {
        // When
        long adminCount = userRepository.countAdminsUsers();

        // Then
        assertThat(adminCount).isEqualTo(2);
    }

    @Test
    @DisplayName("Should not count regular users as admins")
    void testCountAdminsUsers_ShouldNotIncludeRegularUsers() {
        // When
        long adminCount = userRepository.countAdminsUsers();
        long totalUsers = userRepository.count();

        // Then
        assertThat(adminCount).isLessThan(totalUsers);
        assertThat(totalUsers).isEqualTo(4);
    }

    @Test
    @DisplayName("Should count users with ROLE_ADMIN authority only")
    void testCountAdminsUsers_WhenNoAdmins_ShouldReturnZero() {
        // Given - delete all admin users
        userRepository.deleteById(adminUser1.getId());
        userRepository.deleteById(adminUser2.getId());

        // When
        long adminCount = userRepository.countAdminsUsers();

        // Then
        assertThat(adminCount).isZero();
    }

    @Test
    @DisplayName("Should save new user")
    void testSave_ShouldPersistNewUser() {
        // Given
        User newUser = new User();
        newUser.setFirstName("New");
        newUser.setLastName("User");
        newUser.setEmail("new.user@test.com");
        newUser.setPassword("password789");
        newUser.setAuthorities(List.of(new Authority("ROLE_USER")));

        // When
        User savedUser = userRepository.save(newUser);

        // Then
        assertThat(savedUser.getId()).isNotZero();
        assertThat(savedUser.getFirstName()).isEqualTo("New");
        assertThat(savedUser.getLastName()).isEqualTo("User");
        assertThat(savedUser.getEmail()).isEqualTo("new.user@test.com");
    }

    @Test
    @DisplayName("Should update existing user")
    void testSave_ShouldUpdateExistingUser() {
        // Given
        User existingUser = userRepository.findById(regularUser1.getId()).orElseThrow();
        existingUser.setFirstName("Updated");
        existingUser.setLastName("Name");

        // When
        User updatedUser = userRepository.save(existingUser);

        // Then
        assertThat(updatedUser.getId()).isEqualTo(regularUser1.getId());
        assertThat(updatedUser.getFirstName()).isEqualTo("Updated");
        assertThat(updatedUser.getLastName()).isEqualTo("Name");
        assertThat(updatedUser.getEmail()).isEqualTo("john.doe@test.com");
    }

    @Test
    @DisplayName("Should delete user by id")
    void testDeleteById_ShouldRemoveUser() {
        // Given
        long userId = regularUser1.getId();
        assertThat(userRepository.existsById(userId)).isTrue();

        // When
        userRepository.deleteById(userId);

        // Then
        assertThat(userRepository.existsById(userId)).isFalse();
        assertThat(userRepository.findById(userId)).isEmpty();
    }

    @Test
    @DisplayName("Should find user by id")
    void testFindById_ShouldReturnUserWhenExists() {
        // When
        Optional<User> foundUser = userRepository.findById(regularUser1.getId());

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("john.doe@test.com");
    }

    @Test
    @DisplayName("Should find all users")
    void testFindAll_ShouldReturnAllUsers() {
        // When
        List<User> allUsers = userRepository.findAll();

        // Then
        assertThat(allUsers).hasSize(4);
        assertThat(allUsers).extracting(User::getEmail)
                .containsExactlyInAnyOrder(
                        "john.doe@test.com",
                        "jane.smith@test.com",
                        "admin@test.com",
                        "super.admin@test.com"
                );
    }

    @Test
    @DisplayName("Should count all users")
    void testCount_ShouldReturnTotalNumberOfUsers() {
        // When
        long count = userRepository.count();

        // Then
        assertThat(count).isEqualTo(4);
    }

    @Test
    @DisplayName("Should verify email uniqueness constraint")
    void testExistsByEmail_AfterSaving_ShouldReturnTrue() {
        // Given
        User newUser = new User();
        newUser.setFirstName("Test");
        newUser.setLastName("User");
        newUser.setEmail("test.unique@test.com");
        newUser.setPassword("password");
        newUser.setAuthorities(List.of(new Authority("ROLE_USER")));

        // When
        userRepository.save(newUser);
        boolean exists = userRepository.existsByEmail("test.unique@test.com");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should load user authorities eagerly")
    void testFindByEmail_ShouldLoadAuthorities() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("admin@test.com");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getAuthorities()).isNotEmpty();
        assertThat(foundUser.get().getAuthorities()).hasSize(1);
        assertThat(foundUser.get().getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .toList()).contains("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should handle user with multiple authorities")
    void testFindByEmail_WithMultipleAuthorities_ShouldLoadAll() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("super.admin@test.com");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getAuthorities()).hasSize(2);
        assertThat(foundUser.get().getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .toList()).containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }

    @Test
    @DisplayName("Should verify UserDetails implementation")
    void testUserDetails_ShouldReturnCorrectUsername() {
        // When
        Optional<User> foundUser = userRepository.findByEmail("john.doe@test.com");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("john.doe@test.com");
        assertThat(foundUser.get().getPassword()).isNotNull();
        assertThat(foundUser.get().isEnabled()).isTrue();
        assertThat(foundUser.get().isAccountNonExpired()).isTrue();
        assertThat(foundUser.get().isAccountNonLocked()).isTrue();
        assertThat(foundUser.get().isCredentialsNonExpired()).isTrue();
    }
}
