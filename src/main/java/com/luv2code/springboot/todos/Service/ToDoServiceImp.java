package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Todo;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.ToDoRepository;
import com.luv2code.springboot.todos.Request.ToDoRequest;
import com.luv2code.springboot.todos.Response.ToDoResponse;
import com.luv2code.springboot.todos.Util.FindAutenctaeUser;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ToDoServiceImp implements ToDoService {

    private ToDoRepository toDoRepository;
    private FindAutenctaeUser findAutenctaeUser;

    public ToDoServiceImp(ToDoRepository toDoRepository, FindAutenctaeUser findAutenctaeUser) {
        this.toDoRepository = toDoRepository;
        this.findAutenctaeUser = findAutenctaeUser;
    }

    @Override
    @Transactional
    public ToDoResponse createToDo(ToDoRequest toDoRequest) {
        User user = findAutenctaeUser.getAuthenicatedUser();

        Todo todo = new Todo(
                toDoRequest.getTitle(),
                toDoRequest.getDescription(),
                toDoRequest.getPriority(),
                false,
                user);

        Todo savedTodo = toDoRepository.save(todo);
        ToDoResponse toDoResponse = new ToDoResponse(
                savedTodo.getId(),
                savedTodo.getTitle(),
                savedTodo.getDescription(),
                savedTodo.isComplete(),
                savedTodo.getPriority());

        return toDoResponse;
    }

    @Override
    @Transactional
    public List<ToDoResponse> getAllToDos() {
        User user = findAutenctaeUser.getAuthenicatedUser();
        List<Todo> todos = toDoRepository.findByOwner(user);

        return todos.stream()
                .map(todo -> new ToDoResponse(
                        todo.getId(),
                        todo.getTitle(),
                        todo.getDescription(),
                        todo.isComplete(),
                        todo.getPriority()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ToDoResponse toggleToDo(Long id) {
        User user = findAutenctaeUser.getAuthenicatedUser();

        Todo todo = toDoRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Todo not found or you don't have permission to access it"));

        // Toggle the completion status
        todo.setComplete(!todo.isComplete());

        Todo updatedTodo = toDoRepository.save(todo);

        return new ToDoResponse(
                updatedTodo.getId(),
                updatedTodo.getTitle(),
                updatedTodo.getDescription(),
                updatedTodo.isComplete(),
                updatedTodo.getPriority());
    }

    @Override
    @Transactional
    public void deleteToDo(Long id) {
        User user = findAutenctaeUser.getAuthenicatedUser();

        Todo todo = toDoRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Todo not found or you don't have permission to delete it"));

        toDoRepository.delete(todo);
    }
}
