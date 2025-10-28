package com.example.lhubackend.dto;

import lombok.Data;

/**
 * 留言查詢請求DTO
 */
@Data
public class PostQueryRequest {

    private String keyword; // 搜尋關鍵字
    
    private String sortBy = "createTime"; // 排序欄位：createTime, likeCount
    
    private String sortOrder = "desc"; // 排序方向：asc, desc
    
    private Integer page = 0; // 頁碼
    
    private Integer size = 10; // 每頁大小
    
    private Integer daysLimit = 30; // 只顯示指定天數內的留言
    
    private Byte postStatus; // 留言狀態篩選
}
