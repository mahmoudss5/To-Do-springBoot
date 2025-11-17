package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Response.UserRespnose;

import java.util.List;

public interface AdminService {

    List<UserRespnose> getAllUsers();

    UserRespnose promoteToAdmin(Long userId);

    void deleteNonAdminUser(Long userId);
}
