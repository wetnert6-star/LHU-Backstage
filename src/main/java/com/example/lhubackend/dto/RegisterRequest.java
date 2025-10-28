package com.example.lhubackend.dto;

import com.example.lhubackend.entity.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "學號不能為空")
    @Size(max = 20, message = "學號長度不能超過20個字元")
    private String studentId;

    @NotBlank(message = "電子信箱不能為空")
    @Email(message = "電子信箱格式不正確")
    private String email;

    @NotBlank(message = "姓名不能為空")
    @Size(max = 50, message = "姓名長度不能超過50個字元")
    private String realName;

    private User.Gender gender;

    @NotBlank(message = "系所不能為空")
    @Size(max = 100, message = "系所長度不能超過100個字元")
    private String department;

    @Size(max = 20, message = "年級長度不能超過20個字元")
    private String grade;

    @NotBlank(message = "密碼不能為空")
    @Size(min = 6, max = 50, message = "密碼長度必須在6-50個字元之間")
    private String password;
}
