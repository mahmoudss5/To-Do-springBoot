package com.luv2code.springboot.todos.Controllers;

import com.luv2code.springboot.todos.Request.ToDoRequest;
import com.luv2code.springboot.todos.Response.ToDoResponse;
import com.luv2code.springboot.todos.Service.ToDoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(description = "APIs for managing to-do items", name = "To-Do Controller")
@RestController
@RequestMapping("/api/todos")
public class ToDoController {

    private final ToDoService toDoService;

    public ToDoController(ToDoService toDoService) {
        this.toDoService = toDoService;
    }

    @Operation(summary = "Get All To-Do Items", description = "Retrieves all to-do items for the authenticated user.")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping
    public List<ToDoResponse> getAllToDos() {
        return toDoService.getAllToDos();
    }

    @Operation(summary = "Create To-Do Item", description = "Creates a new to-do item for the authenticated user.")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ToDoResponse createToDo(@Valid @RequestBody ToDoRequest toDoRequest) {
        return toDoService.createToDo(toDoRequest);
    }

    @Operation(summary = "Toggle To-Do Item", description = "Toggles the completion status of a to-do item for the authenticated user.")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/{id}/toggle")
    public ToDoResponse toggleToDo(@PathVariable Long id) {
        return toDoService.toggleToDo(id);
    }

    @Operation(summary = "Delete To-Do Item", description = "Deletes a to-do item for the authenticated user.")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteToDo(@PathVariable Long id) {
        toDoService.deleteToDo(id);
    }
}
