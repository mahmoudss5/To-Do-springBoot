package com.luv2code.springboot.todos.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotEmpty(message = "First name must not be empty")
    @Size(min = 1 , max = 50, message = "First name must be between 1 and 50 characters")
    private String firstName;

    @NotEmpty(message = "last name must not be empty")
    @Size(min = 1 , max = 50, message = "last name must be between 1 and 50 characters")
    private String lastName;

    @NotEmpty(message = "email name must not be empty")
    @Email(message = "invalid email format")
    private String email;

    @NotEmpty(message = "password must not be empty")
    @Size(min = 5 , max = 50, message = "password must be between 5 and 50 characters")
    private String password;


    public RegisterRequest(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

