package com.luv2code.springboot.todos.Controllers;

import com.luv2code.springboot.todos.Request.PasswordUpdateRequest;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/users")
@RestController
@Tag(name = "User Controller", description = "APIs for user operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get User Info", description = "Retrieves information about the authenticated user.")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/user/info")
    public UserRespnose getuser() {
        return userService.getUserInfo();
    }

    @Operation(summary = "Delete User", description = "Deletes the authenticated user's account.")
    @ResponseStatus(HttpStatus.OK)
    @DeleteMapping
    public void deleteUser() {
        userService.deleteUser();
    }

    @Operation(summary = "Update Password", description = "Updates the authenticated user's password.")
    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/password")
    public void passwordUpdate(@Valid @RequestBody PasswordUpdateRequest request) {
        userService.updatepassword(request);

    }
}
