package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Request.AuthenicationRequest;
import com.luv2code.springboot.todos.Request.RegisterRequest;
import com.luv2code.springboot.todos.Response.AuthencationResponse;

public interface AuthenticationService {

void RegisterUser(RegisterRequest input) throws Exception;

AuthencationResponse loginUser(AuthenicationRequest input) throws Exception;
}
