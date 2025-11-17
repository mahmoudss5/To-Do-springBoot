package com.luv2code.springboot.todos.Request;

import jakarta.validation.constraints.*;

public class ToDoRequest {


    @NotEmpty(message = "title must not be empty")
    @Size(min = 1, max = 100)
    private String title;
    @NotEmpty(message = "description must not be empty")
    @Size(min = 1, max = 100)
    private String description;

    @NotNull(message = "priority must not be empty")
    @Min(1)
    @Max(5)
    private int priority;
    public ToDoRequest() {
    }

    public ToDoRequest(String title, String description, int priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }
}
