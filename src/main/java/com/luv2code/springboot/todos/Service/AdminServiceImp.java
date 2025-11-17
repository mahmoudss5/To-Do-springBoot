package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Util.FindAutenctaeUser;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImp implements AdminService {

    private final UserRepository userRepository;
    private final FindAutenctaeUser findAutenctaeUser;

    public AdminServiceImp(UserRepository userRepository, FindAutenctaeUser findAutenctaeUser) {
        this.userRepository = userRepository;
        this.findAutenctaeUser = findAutenctaeUser;
    }

    private void checkAdminAccess() {
        User currentUser = findAutenctaeUser.getAuthenicatedUser();
        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (!isAdmin) {
            throw new AccessDeniedException("Only administrators can perform this action.");
        }
    }

    @Override
    @Transactional
    public List<UserRespnose> getAllUsers() {
        checkAdminAccess();

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(user -> {
                    String fullName = user.getFirstName() + " " + user.getLastName();
                    return new UserRespnose(
                            user.getId(),
                            fullName,
                            user.getEmail(),
                            user.getAuthorities().stream()
                                    .map(auth -> (Authority) auth)
                                    .toList());
                })
                .toList();
    }

    @Override
    @Transactional
    public UserRespnose promoteToAdmin(Long userId) {
        checkAdminAccess();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        // Check if user is already an admin
        boolean isAlreadyAdmin = user.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (isAlreadyAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is already an administrator");
        }

        // Add ROLE_ADMIN to user's authorities
        List<Authority> authorities = new ArrayList<>();
        // Copy existing authorities
        for (var auth : user.getAuthorities()) {
            if (auth instanceof Authority) {
                authorities.add((Authority) auth);
            }
        }
        // Add ROLE_ADMIN if not already present
        authorities.add(new Authority("ROLE_ADMIN"));
        user.setAuthorities(authorities);

        User updatedUser = userRepository.save(user);

        String fullName = updatedUser.getFirstName() + " " + updatedUser.getLastName();
        return new UserRespnose(
                updatedUser.getId(),
                fullName,
                updatedUser.getEmail(),
                updatedUser.getAuthorities().stream()
                        .map(auth -> (Authority) auth)
                        .toList());
    }

    @Override
    @Transactional
    public void deleteNonAdminUser(Long userId) {
        checkAdminAccess();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        // Check if user is an admin
        boolean isAdmin = user.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot delete an administrator. Only non-admin users can be deleted.");
        }

        userRepository.delete(user);
    }
}
