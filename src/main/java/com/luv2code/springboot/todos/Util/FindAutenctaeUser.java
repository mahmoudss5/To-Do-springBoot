package com.luv2code.springboot.todos.Util;

import com.luv2code.springboot.todos.Entity.User;
import org.springframework.stereotype.Repository;

@Repository
public interface FindAutenctaeUser {
    User getAuthenicatedUser();
}
