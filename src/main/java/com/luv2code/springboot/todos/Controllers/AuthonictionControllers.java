package com.luv2code.springboot.todos.Controllers;

import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Request.AuthenicationRequest;
import com.luv2code.springboot.todos.Request.RegisterRequest;
import com.luv2code.springboot.todos.Response.AuthencationResponse;
import com.luv2code.springboot.todos.Service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication Controller", description = "APIs for user authentication and registration")
public class AuthonictionControllers {

private final AuthenticationService authenticationService;
private  final UserRepository userRepository;

    public AuthonictionControllers(AuthenticationService authenticationService, UserRepository userRepository) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Register a new user", description = "Creates a new user account with the provided registration details.")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public void RegisterUser(@Valid @RequestBody RegisterRequest input) throws Exception {
        authenticationService.RegisterUser(input);

    }


    @Operation(summary = "User login", description = "Authenticates a user and returns a JWT token upon successful login.")
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/login")
    public AuthencationResponse login(@Valid @RequestBody AuthenicationRequest request) throws Exception {

        return authenticationService.loginUser(request);
    }
}
