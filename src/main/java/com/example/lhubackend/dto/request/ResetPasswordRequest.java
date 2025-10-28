package com.example.lhubackend.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResetPasswordRequest {
    
    @JsonProperty("resetToken")
    private String resetToken;
    
    @JsonProperty("newPassword")
    private String newPassword;
    
    @JsonProperty("confirmPassword")
    private String confirmPassword;
    
    public ResetPasswordRequest() {}
    
    public ResetPasswordRequest(String resetToken, String newPassword, String confirmPassword) {
        this.resetToken = resetToken;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
    
    public String getResetToken() {
        return resetToken;
    }
    
    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
