package com.luv2code.springboot.todos.Repositroy;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.Todo;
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
@DisplayName("ToDoRepository Tests")
class ToDoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ToDoRepository toDoRepository;

    private User testUser1;
    private User testUser2;
    private Todo todo1;
    private Todo todo2;
    private Todo todo3;

    @BeforeEach
    void setUp() {
        // Create test users
        testUser1 = new User();
        testUser1.setFirstName("John");
        testUser1.setLastName("Doe");
        testUser1.setEmail("john.doe@test.com");
        testUser1.setPassword("password123");
        testUser1.setAuthorities(List.of(new Authority("ROLE_USER")));
        testUser1 = entityManager.persistAndFlush(testUser1);

        testUser2 = new User();
        testUser2.setFirstName("Jane");
        testUser2.setLastName("Smith");
        testUser2.setEmail("jane.smith@test.com");
        testUser2.setPassword("password456");
        testUser2.setAuthorities(List.of(new Authority("ROLE_USER")));
        testUser2 = entityManager.persistAndFlush(testUser2);

        // Create test todos
        todo1 = new Todo("Buy groceries", "Buy milk, eggs, and bread", 1, false, testUser1);
        todo1 = entityManager.persistAndFlush(todo1);

        todo2 = new Todo("Complete project", "Finish the Spring Boot project", 2, false, testUser1);
        todo2 = entityManager.persistAndFlush(todo2);

        todo3 = new Todo("Read book", "Read Spring in Action", 3, true, testUser2);
        todo3 = entityManager.persistAndFlush(todo3);

        entityManager.clear();
    }

    @Test
    @DisplayName("Should find all todos by owner")
    void testFindByOwner_ShouldReturnAllTodosForUser() {
        // When
        List<Todo> user1Todos = toDoRepository.findByOwner(testUser1);
        List<Todo> user2Todos = toDoRepository.findByOwner(testUser2);

        // Then
        assertThat(user1Todos).hasSize(2);
        assertThat(user1Todos).extracting(Todo::getTitle)
                .containsExactlyInAnyOrder("Buy groceries", "Complete project");

        assertThat(user2Todos).hasSize(1);
        assertThat(user2Todos).extracting(Todo::getTitle)
                .containsExactly("Read book");
    }

    @Test
    @DisplayName("Should return empty list when user has no todos")
    void testFindByOwner_WhenUserHasNoTodos_ShouldReturnEmptyList() {
        // Given
        User newUser = new User();
        newUser.setFirstName("New");
        newUser.setLastName("User");
        newUser.setEmail("new.user@test.com");
        newUser.setPassword("password789");
        newUser.setAuthorities(List.of(new Authority("ROLE_USER")));
        newUser = entityManager.persistAndFlush(newUser);

        // When
        List<Todo> todos = toDoRepository.findByOwner(newUser);

        // Then
        assertThat(todos).isEmpty();
    }

    @Test
    @DisplayName("Should find todo by id and owner")
    void testFindByIdAndOwner_ShouldReturnTodoWhenExists() {
        // When
        Optional<Todo> foundTodo = toDoRepository.findByIdAndOwner(todo1.getId(), testUser1);

        // Then
        assertThat(foundTodo).isPresent();
        assertThat(foundTodo.get().getTitle()).isEqualTo("Buy groceries");
        assertThat(foundTodo.get().getDescription()).isEqualTo("Buy milk, eggs, and bread");
        assertThat(foundTodo.get().getPriority()).isEqualTo(1);
        assertThat(foundTodo.get().isComplete()).isFalse();
    }

    @Test
    @DisplayName("Should not find todo when id exists but owner is different")
    void testFindByIdAndOwner_WhenOwnerIsDifferent_ShouldReturnEmpty() {
        // When
        Optional<Todo> foundTodo = toDoRepository.findByIdAndOwner(todo1.getId(), testUser2);

        // Then
        assertThat(foundTodo).isEmpty();
    }

    @Test
    @DisplayName("Should not find todo when id does not exist")
    void testFindByIdAndOwner_WhenIdDoesNotExist_ShouldReturnEmpty() {
        // When
        Optional<Todo> foundTodo = toDoRepository.findByIdAndOwner(999L, testUser1);

        // Then
        assertThat(foundTodo).isEmpty();
    }

    @Test
    @DisplayName("Should save new todo")
    void testSave_ShouldPersistNewTodo() {
        // Given
        Todo newTodo = new Todo("New Task", "This is a new task", 1, false, testUser1);

        // When
        Todo savedTodo = toDoRepository.save(newTodo);

        // Then
        assertThat(savedTodo.getId()).isNotZero();
        assertThat(savedTodo.getTitle()).isEqualTo("New Task");
        assertThat(savedTodo.getDescription()).isEqualTo("This is a new task");
        assertThat(savedTodo.getPriority()).isEqualTo(1);
        assertThat(savedTodo.isComplete()).isFalse();
        assertThat(savedTodo.getOwner()).isEqualTo(testUser1);
    }

    @Test
    @DisplayName("Should update existing todo")
    void testSave_ShouldUpdateExistingTodo() {
        // Given
        Todo existingTodo = toDoRepository.findById(todo1.getId()).orElseThrow();
        existingTodo.setComplete(true);
        existingTodo.setDescription("Updated description");

        // When
        Todo updatedTodo = toDoRepository.save(existingTodo);

        // Then
        assertThat(updatedTodo.getId()).isEqualTo(todo1.getId());
        assertThat(updatedTodo.isComplete()).isTrue();
        assertThat(updatedTodo.getDescription()).isEqualTo("Updated description");
    }

    @Test
    @DisplayName("Should delete todo by id")
    void testDeleteById_ShouldRemoveTodo() {
        // Given
        long todoId = todo1.getId();
        assertThat(toDoRepository.existsById(todoId)).isTrue();

        // When
        toDoRepository.deleteById(todoId);

        // Then
        assertThat(toDoRepository.existsById(todoId)).isFalse();
        assertThat(toDoRepository.findById(todoId)).isEmpty();
    }

    @Test
    @DisplayName("Should find todo by id")
    void testFindById_ShouldReturnTodoWhenExists() {
        // When
        Optional<Todo> foundTodo = toDoRepository.findById(todo1.getId());

        // Then
        assertThat(foundTodo).isPresent();
        assertThat(foundTodo.get().getTitle()).isEqualTo("Buy groceries");
    }

    @Test
    @DisplayName("Should count all todos")
    void testCount_ShouldReturnTotalNumberOfTodos() {
        // When
        long count = toDoRepository.count();

        // Then
        assertThat(count).isEqualTo(3);
    }

    @Test
    @DisplayName("Should check if todo exists by id")
    void testExistsById_ShouldReturnTrueWhenExists() {
        // When
        boolean exists = toDoRepository.existsById(todo1.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when todo does not exist")
    void testExistsById_ShouldReturnFalseWhenNotExists() {
        // When
        boolean exists = toDoRepository.existsById(999L);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should find all todos")
    void testFindAll_ShouldReturnAllTodos() {
        // When
        Iterable<Todo> allTodos = toDoRepository.findAll();

        // Then
        assertThat(allTodos).hasSize(3);
    }

    @Test
    @DisplayName("Should verify todo ownership")
    void testFindByOwner_ShouldOnlyReturnTodosOwnedBySpecificUser() {
        // When
        List<Todo> user1Todos = toDoRepository.findByOwner(testUser1);

        // Then
        assertThat(user1Todos).allMatch(todo -> todo.getOwner().getId() == testUser1.getId());
    }
}
