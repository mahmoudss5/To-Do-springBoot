package com.luv2code.springboot.todos.Repositroy;

import com.luv2code.springboot.todos.Entity.Todo;
import com.luv2code.springboot.todos.Entity.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ToDoRepository extends CrudRepository<Todo, Long> {
    List<Todo> findByOwner(User owner);

    Optional<Todo> findByIdAndOwner(Long id, User owner);
}
