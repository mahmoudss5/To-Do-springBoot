package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.Todo;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.ToDoRepository;
import com.luv2code.springboot.todos.Request.ToDoRequest;
import com.luv2code.springboot.todos.Response.ToDoResponse;
import com.luv2code.springboot.todos.Util.FindAutenctaeUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ToDoServiceImp Tests")
class ToDoServiceImpTest {

    @Mock
    private ToDoRepository toDoRepository;

    @Mock
    private FindAutenctaeUser findAutenctaeUser;

    @InjectMocks
    private ToDoServiceImp toDoService;

    private User testUser;
    private Todo testTodo;
    private ToDoRequest testRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john@test.com");
        testUser.setPassword("password");
        testUser.setAuthorities(List.of(new Authority("ROLE_USER")));

        testTodo = new Todo("Test Todo", "Test Description", 1, false, testUser);
        testTodo.setId(1L);

        testRequest = new ToDoRequest("Test Todo", "Test Description", 1);
    }

    @Test
    @DisplayName("Should create a new todo successfully")
    void createToDo_ShouldReturnCreatedTodo() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.save(any(Todo.class))).thenReturn(testTodo);

        // When
        ToDoResponse response = toDoService.createToDo(testRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Test Todo");
        assertThat(response.getDescription()).isEqualTo("Test Description");
        assertThat(response.getPriority()).isEqualTo(1);
        assertThat(response.isCompleted()).isFalse();

        verify(findAutenctaeUser).getAuthenicatedUser();
        verify(toDoRepository).save(any(Todo.class));
    }

    @Test
    @DisplayName("Should get all todos for authenticated user")
    void getAllToDos_ShouldReturnUserTodos() {
        // Given
        Todo todo1 = new Todo("Todo 1", "Description 1", 1, false, testUser);
        todo1.setId(1L);
        Todo todo2 = new Todo("Todo 2", "Description 2", 2, true, testUser);
        todo2.setId(2L);

        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByOwner(testUser)).thenReturn(Arrays.asList(todo1, todo2));

        // When
        List<ToDoResponse> responses = toDoService.getAllToDos();

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getTitle()).isEqualTo("Todo 1");
        assertThat(responses.get(1).getTitle()).isEqualTo("Todo 2");
        assertThat(responses.get(1).isCompleted()).isTrue();

        verify(findAutenctaeUser).getAuthenicatedUser();
        verify(toDoRepository).findByOwner(testUser);
    }

    @Test
    @DisplayName("Should return empty list when user has no todos")
    void getAllToDos_WhenNoTodos_ShouldReturnEmptyList() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByOwner(testUser)).thenReturn(Collections.emptyList());

        // When
        List<ToDoResponse> responses = toDoService.getAllToDos();

        // Then
        assertThat(responses).isEmpty();
    }

    @Test
    @DisplayName("Should toggle todo completion status from false to true")
    void toggleToDo_WhenNotComplete_ShouldSetToComplete() {
        // Given
        testTodo.setComplete(false);
        Todo toggledTodo = new Todo("Test Todo", "Test Description", 1, true, testUser);
        toggledTodo.setId(1L);

        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByIdAndOwner(1L, testUser)).thenReturn(Optional.of(testTodo));
        when(toDoRepository.save(any(Todo.class))).thenReturn(toggledTodo);

        // When
        ToDoResponse response = toDoService.toggleToDo(1L);

        // Then
        assertThat(response.isCompleted()).isTrue();
        verify(toDoRepository).save(any(Todo.class));
    }

    @Test
    @DisplayName("Should toggle todo completion status from true to false")
    void toggleToDo_WhenComplete_ShouldSetToNotComplete() {
        // Given
        testTodo.setComplete(true);
        Todo toggledTodo = new Todo("Test Todo", "Test Description", 1, false, testUser);
        toggledTodo.setId(1L);

        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByIdAndOwner(1L, testUser)).thenReturn(Optional.of(testTodo));
        when(toDoRepository.save(any(Todo.class))).thenReturn(toggledTodo);

        // When
        ToDoResponse response = toDoService.toggleToDo(1L);

        // Then
        assertThat(response.isCompleted()).isFalse();
    }

    @Test
    @DisplayName("Should throw exception when toggling non-existent todo")
    void toggleToDo_WhenTodoNotFound_ShouldThrowException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByIdAndOwner(999L, testUser)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> toDoService.toggleToDo(999L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Todo not found");

        verify(toDoRepository, never()).save(any(Todo.class));
    }

    @Test
    @DisplayName("Should delete todo successfully")
    void deleteToDo_ShouldDeleteTodo() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByIdAndOwner(1L, testUser)).thenReturn(Optional.of(testTodo));

        // When
        toDoService.deleteToDo(1L);

        // Then
        verify(toDoRepository).delete(testTodo);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent todo")
    void deleteToDo_WhenTodoNotFound_ShouldThrowException() {
        // Given
        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(testUser);
        when(toDoRepository.findByIdAndOwner(999L, testUser)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> toDoService.deleteToDo(999L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Todo not found");

        verify(toDoRepository, never()).delete(any(Todo.class));
    }

    @Test
    @DisplayName("Should not allow user to access another user's todo")
    void toggleToDo_WhenNotOwner_ShouldThrowException() {
        // Given
        User anotherUser = new User();
        anotherUser.setId(2L);

        when(findAutenctaeUser.getAuthenicatedUser()).thenReturn(anotherUser);
        when(toDoRepository.findByIdAndOwner(1L, anotherUser)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> toDoService.toggleToDo(1L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
