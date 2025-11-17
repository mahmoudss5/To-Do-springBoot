package com.luv2code.springboot.todos.Response;

public class AuthencationResponse {

    private String Token;
    public AuthencationResponse(String token) {
        Token = token;
    }
    public String getToken() {
        return Token;
    }
    public  void setToken(String token) {
        Token = token;
    }
}
