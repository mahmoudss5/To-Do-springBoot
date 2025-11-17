package com.luv2code.springboot.todos.Util;

import com.luv2code.springboot.todos.Entity.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FindAuthencatedUserImpl implements  FindAutenctaeUser {
    @Override
    public User getAuthenicatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Check if authentication is null, not authenticated, or anonymous user
        if (authentication == null || !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {
            throw new AccessDeniedException("You are not authorized to perform this action.");
        }
        User user = (User) authentication.getPrincipal();
        return user;
    }
}
