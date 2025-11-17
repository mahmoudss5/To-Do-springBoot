package com.luv2code.springboot.todos.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AuthenicationRequest {

    @Email
    @NotEmpty(message = "email must not be empty")
    private  String email;

    @NotEmpty
    @Size(min = 1 , max = 50, message = "password must be between 5 and 50 characters")
    private  String password;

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
