package com.example.lhubackend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ForgotPasswordRequest {
    
    @JsonProperty("studentId")
    private String studentId;
    
    @JsonProperty("email")
    private String email;
    
    public ForgotPasswordRequest() {}
    
    public ForgotPasswordRequest(String studentId, String email) {
        this.studentId = studentId;
        this.email = email;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
}
