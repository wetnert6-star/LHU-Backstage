package com.example.lhubackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {
    
    private String message;
    private String studentId;
    private String email;
    private String realName;
    
    public static RegisterResponse success(String studentId, String email, String realName) {
        return RegisterResponse.builder()
                .message("註冊成功")
                .studentId(studentId)
                .email(email)
                .realName(realName)
                .build();
    }
}
