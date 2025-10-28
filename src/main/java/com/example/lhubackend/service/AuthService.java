package com.example.lhubackend.service;

import com.example.lhubackend.dto.request.ForgotPasswordRequest;
import com.example.lhubackend.dto.request.LoginRequest;
import com.example.lhubackend.dto.request.ResetPasswordRequest;
import com.example.lhubackend.dto.request.UpdatePasswordRequest;
import com.example.lhubackend.dto.RegisterRequest;
import com.example.lhubackend.dto.response.LoginResponse;
import com.example.lhubackend.dto.response.RegisterResponse;
import com.example.lhubackend.dto.response.UserInfoResponse;

public interface AuthService {
    
    LoginResponse login(LoginRequest request);
    
    RegisterResponse register(RegisterRequest request);
    
    void logout(String token);
    
    Boolean validateToken(String token);
    
    void updatePassword(String token, UpdatePasswordRequest request);
    
    UserInfoResponse getUserInfo(String token);
    
    void forgotPassword(ForgotPasswordRequest request);
    
    void resetPassword(ResetPasswordRequest request);
    
    Boolean validateResetToken(String token);
    
    org.springframework.http.ResponseEntity<String> testPasswordValidation(String studentId, String password);
}
