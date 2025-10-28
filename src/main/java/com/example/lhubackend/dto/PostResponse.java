package com.example.lhubackend.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 留言響應DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostResponse {

    private Long postId;
    
    private Long userId;
    
    private String userName;
    
    private String postContent;
    
    private Byte postStatus;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Long likeCount; // 按讚數
    
    private Boolean isLiked; // 當前用戶是否已按讚
    
    private Long replyCount; // 回覆數
    
    private List<PostReplyResponse> replies; // 回覆列表
}
