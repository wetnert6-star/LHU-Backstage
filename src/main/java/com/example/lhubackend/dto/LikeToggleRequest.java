package com.example.lhubackend.dto;

import lombok.Data;

/**
 * 按讚切換請求DTO
 */
@Data
public class LikeToggleRequest {

    private Long postId;
    
    private Long userId;
}
