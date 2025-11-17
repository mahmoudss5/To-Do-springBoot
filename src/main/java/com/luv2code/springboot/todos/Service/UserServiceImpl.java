package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Request.PasswordUpdateRequest;
import com.luv2code.springboot.todos.Response.UserRespnose;
import com.luv2code.springboot.todos.Util.FindAutenctaeUser;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserServiceImpl implements UserService {
    final private UserRepository userRepository;
    final private FindAutenctaeUser findAutenctaeUser;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, FindAutenctaeUser findAutenctaeUser,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.findAutenctaeUser = findAutenctaeUser;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserRespnose getUserInfo() {
        User user = findAutenctaeUser.getAuthenicatedUser();

        // Build full name from first and last name
        String fullName = user.getFirstName() + " " + user.getLastName();

        return new UserRespnose(
                user.getId(),
                fullName,
                user.getEmail(),
                user.getAuthorities().stream()
                        .map(auth -> (Authority) auth)
                        .toList());
    }

    @Override
    public void deleteUser() {
        User user = findAutenctaeUser.getAuthenicatedUser();

        // make sure that is not the last admim in database
        if (isLastAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot delete the last admin user.");
        }

        userRepository.delete(user);
    }

    @Override
    public void updatepassword(PasswordUpdateRequest request) {
        User user = findAutenctaeUser.getAuthenicatedUser();
        if (!isOldPasswordValid(user, request.getOldPassword())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Old password is not valid.");
        }

        if (!isnewpasswordConfirmed(request.getNewPassword(), request.getNewPassword2())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "New password and confirm password do not match.");
        }
        if (isnewpasswordequalOldpassword(request.getNewPassword(), request.getOldPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "New password must be different from old password.");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private boolean isnewpasswordequalOldpassword(String newPassword, String oldPassword) {
        return newPassword.equals(oldPassword);
    }

    private boolean isOldPasswordValid(User user, String oldPassword) {
        return passwordEncoder.matches(oldPassword, user.getPassword());
    }

    private boolean isnewpasswordConfirmed(String newPassword, String confirmPassword) {
        return newPassword.equals(confirmPassword);
    }

    private Boolean isLastAdmin(User user) {
        boolean isadmin = user.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (isadmin) {
            long adminCount = userRepository.countAdminsUsers();
            return adminCount <= 1;
        }
        return false;
    }
}
