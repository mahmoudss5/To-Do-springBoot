package com.luv2code.springboot.todos.Request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class PasswordUpdateRequest {

    @NotEmpty(message = "password must not be empty")
    @Size(min = 5 , max = 50, message = "the old password must be between 5 and 50 characters")
    private String oldPassword;

    @NotEmpty(message = "password must not be empty")
    @Size(min = 5 , max = 50, message = "the old password must be between 5 and 50 characters")
    private String newPassword;

    @NotEmpty(message = "confirmed password must not be empty")
    @Size(min = 5 , max = 50, message = "the new password must be between 5 and 50 characters")
    private String newPassword2;
    public PasswordUpdateRequest() {
    }
    public PasswordUpdateRequest(String oldPassword, String newPassword, String newPassword2) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
        this.newPassword2 = newPassword2;
    }

    public String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getNewPassword2() {
        return newPassword2;
    }

    public void setNewPassword2(String newPassword2) {
        this.newPassword2 = newPassword2;
    }
}
