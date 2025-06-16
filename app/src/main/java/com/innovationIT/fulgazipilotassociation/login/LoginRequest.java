package com.innovationIT.fulgazipilotassociation.login;

public class LoginRequest {
    private String phone;
    private String password;
    private String device_token;

    public LoginRequest(String phone, String password, String device_token) {
        this.phone = phone;
        this.password = password;
        this.device_token = device_token;
    }
}

