package com.example.lhubackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 留言請求DTO
 */
@Data
public class PostRequest {

    private Long postId;

    @NotNull(message = "用戶ID不能為空")
    private Long userId;

    @Size(max = 20, message = "用戶名稱不能超過20個字元")
    private String userName;

    @NotBlank(message = "留言內容不能為空")
    @Size(max = 100, message = "留言內容不能超過100個字元")
    private String postContent;

    private Byte postStatus;
}
