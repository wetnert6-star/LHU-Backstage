package com.example.lhubackend.dto;

import lombok.Data;

/**
 * 關閉回覆請求DTO
 */
@Data
public class CloseReplyRequest {

    private Long postId;
    
    private Long userId; // 操作者ID，需要權限驗證
}
