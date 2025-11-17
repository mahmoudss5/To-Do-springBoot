package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Request.PasswordUpdateRequest;
import com.luv2code.springboot.todos.Response.UserRespnose;

public interface UserService {
    UserRespnose getUserInfo();
    void deleteUser();

    void updatepassword(PasswordUpdateRequest request);
}

