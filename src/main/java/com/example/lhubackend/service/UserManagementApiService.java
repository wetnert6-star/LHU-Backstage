package com.example.lhubackend.service;

import java.util.Map;

public interface UserManagementApiService {

    /**
     * 查詢所有使用者列表
     */
    Map<String, Object> getAllUsers(int page, int size, String sortBy, String sortDir, String currentUsername);

    /**
     * 查詢特定使用者
     */
    Map<String, Object> getUserById(Long id, String currentUsername, String currentRole);

    /**
     * 創建使用者
     */
    Map<String, Object> createUser(Map<String, Object> userData, String currentUsername);

    /**
     * 更新使用者資料
     */
    Map<String, Object> updateUser(Long id, Map<String, Object> userData, String currentUsername, String currentRole);

    /**
     * 刪除使用者
     */
    Map<String, Object> deleteUser(Long id, String currentUsername);

    /**
     * 重設使用者密碼
     */
    Map<String, Object> resetUserPassword(Long id, Map<String, String> passwordData, String currentUsername);

    /**
     * 搜尋使用者
     */
    Map<String, Object> searchUsers(String keyword, String searchType, int page, int size, String currentUsername);

    /**
     * 查詢使用者統計
     */
    Map<String, Object> getUserStatistics(String currentUsername);

    /**
     * 檢查使用者是否可以存取特定用戶資料（用於安全檢查）
     */
    boolean canAccessUser(String username, Long userId);
}
