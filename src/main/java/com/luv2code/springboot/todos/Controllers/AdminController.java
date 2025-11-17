package com.luv2code.springboot.todos.Controllers;

import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(description = "Admin APIs for managing users", name = "Admin Controller")
@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @Operation(summary = "Get All Users", description = "Retrieves all users in the system. Only accessible by administrators.")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/users")
    public List<UserRespnose> getAllUsers() {
        return adminService.getAllUsers();
    }

    @Operation(summary = "Promote User to Admin", description = "Promotes a user to administrator role. Only accessible by administrators.")
    @ResponseStatus(HttpStatus.OK)
    @PatchMapping("/users/{userId}/promote")
    public UserRespnose promoteToAdmin(@PathVariable Long userId) {
        return adminService.promoteToAdmin(userId);
    }

    @Operation(summary = "Delete Non-Admin User", description = "Deletes a non-administrator user. Only accessible by administrators. Cannot delete admin users.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/users/{userId}")
    public void deleteNonAdminUser(@PathVariable Long userId) {
        adminService.deleteNonAdminUser(userId);
    }
}
