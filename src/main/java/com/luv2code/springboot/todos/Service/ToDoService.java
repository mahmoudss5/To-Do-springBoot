package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Request.ToDoRequest;
import com.luv2code.springboot.todos.Response.ToDoResponse;

import java.util.List;

public interface ToDoService {

    ToDoResponse createToDo(ToDoRequest toDoRequest);

    List<ToDoResponse> getAllToDos();

    ToDoResponse toggleToDo(Long id);

    void deleteToDo(Long id);
}
