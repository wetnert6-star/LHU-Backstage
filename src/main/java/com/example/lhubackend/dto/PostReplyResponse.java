package com.example.lhubackend.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 留言回覆響應DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostReplyResponse {

    private Long replyId;
    
    private Long postId;
    
    private Long userId;
    
    private String userName;
    
    private String content;
    
    private LocalDateTime createTime;
}
