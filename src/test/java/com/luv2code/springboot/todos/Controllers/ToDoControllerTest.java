package com.luv2code.springboot.todos.Controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.luv2code.springboot.todos.Request.ToDoRequest;
import com.luv2code.springboot.todos.Response.ToDoResponse;
import com.luv2code.springboot.todos.Service.ToDoService;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ToDoController Tests")
class ToDoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ToDoService toDoService;

    @InjectMocks
    private ToDoController toDoController;

    private ObjectMapper objectMapper;
    private ToDoResponse testResponse;
    private ToDoRequest testRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(toDoController).build();
        objectMapper = new ObjectMapper();

        testResponse = new ToDoResponse(1L, "Test Todo", "Test Description", false, 1);
        testRequest = new ToDoRequest("Test Todo", "Test Description", 1);
    }

    @Test
    @DisplayName("Should get all todos")
    void getAllToDos_ShouldReturnTodoList() throws Exception {
        // Given
        ToDoResponse todo1 = new ToDoResponse(1L, "Todo 1", "Description 1", false, 1);
        ToDoResponse todo2 = new ToDoResponse(2L, "Todo 2", "Description 2", true, 2);
        when(toDoService.getAllToDos()).thenReturn(Arrays.asList(todo1, todo2));

        // When/Then
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Todo 1"))
                .andExpect(jsonPath("$[1].title").value("Todo 2"))
                .andExpect(jsonPath("$[1].completed").value(true));

        verify(toDoService).getAllToDos();
    }

    @Test
    @DisplayName("Should return empty list when no todos")
    void getAllToDos_WhenNoTodos_ShouldReturnEmptyList() throws Exception {
        // Given
        when(toDoService.getAllToDos()).thenReturn(Collections.emptyList());

        // When/Then
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Should create a new todo")
    void createToDo_ShouldReturnCreatedTodo() throws Exception {
        // Given
        when(toDoService.createToDo(any(ToDoRequest.class))).thenReturn(testResponse);

        // When/Then
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Todo"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.priority").value(1))
                .andExpect(jsonPath("$.completed").value(false));

        verify(toDoService).createToDo(any(ToDoRequest.class));
    }

    @Test
    @DisplayName("Should toggle todo completion status")
    void toggleToDo_ShouldReturnToggledTodo() throws Exception {
        // Given
        ToDoResponse toggledResponse = new ToDoResponse(1L, "Test Todo", "Test Description", true, 1);
        when(toDoService.toggleToDo(1L)).thenReturn(toggledResponse);

        // When/Then
        mockMvc.perform(patch("/api/todos/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.completed").value(true));

        verify(toDoService).toggleToDo(1L);
    }

    @Test
    @DisplayName("Should delete todo")
    void deleteToDo_ShouldReturnNoContent() throws Exception {
        // Given
        doNothing().when(toDoService).deleteToDo(1L);

        // When/Then
        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent());

        verify(toDoService).deleteToDo(1L);
    }

    @Test
    @DisplayName("Should handle different todo IDs for toggle")
    void toggleToDo_WithDifferentIds_ShouldCallServiceWithCorrectId() throws Exception {
        // Given
        ToDoResponse response = new ToDoResponse(5L, "Another Todo", "Description", false, 3);
        when(toDoService.toggleToDo(5L)).thenReturn(response);

        // When/Then
        mockMvc.perform(patch("/api/todos/5/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));

        verify(toDoService).toggleToDo(5L);
    }

    @Test
    @DisplayName("Should handle different todo IDs for delete")
    void deleteToDo_WithDifferentIds_ShouldCallServiceWithCorrectId() throws Exception {
        // Given
        doNothing().when(toDoService).deleteToDo(10L);

        // When/Then
        mockMvc.perform(delete("/api/todos/10"))
                .andExpect(status().isNoContent());

        verify(toDoService).deleteToDo(10L);
    }

    @Test
    @DisplayName("Should return todos with all fields")
    void getAllToDos_ShouldReturnCompleteToDoData() throws Exception {
        // Given
        ToDoResponse todo = new ToDoResponse(1L, "Complete Task", "Full Description", true, 5);
        when(toDoService.getAllToDos()).thenReturn(List.of(todo));

        // When/Then
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Complete Task"))
                .andExpect(jsonPath("$[0].description").value("Full Description"))
                .andExpect(jsonPath("$[0].completed").value(true))
                .andExpect(jsonPath("$[0].priority").value(5));
    }
}
