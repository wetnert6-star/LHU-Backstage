package com.example.lhubackend.service.impl;

import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.UserManagementApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserManagementApiServiceImpl implements UserManagementApiService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Map<String, Object> getAllUsers(int page, int size, String sortBy, String sortDir, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 創建排序
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : 
                       Sort.by(sortBy).ascending();
            
            // 創建分頁請求
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // 查詢使用者
            Page<User> userPage = userRepository.findAll(pageable);
            
            // 轉換為響應格式
            List<Map<String, Object>> users = userPage.getContent().stream()
                .map(this::convertUserToMap)
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "查詢使用者列表成功");
            result.put("data", Map.of(
                "users", users,
                "totalElements", userPage.getTotalElements(),
                "totalPages", userPage.getTotalPages(),
                "currentPage", page,
                "size", size,
                "hasNext", userPage.hasNext(),
                "hasPrevious", userPage.hasPrevious()
            ));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢使用者列表失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getUserById(Long id, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<User> userOpt = userRepository.findById(id);
            
            if (userOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "使用者不存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            User user = userOpt.get();
            
            // 檢查權限：非管理員只能查看自己的資料
            if (!"ADMIN".equals(currentRole) && !user.getUsername().equals(currentUsername)) {
                result.put("success", false);
                result.put("message", "權限不足，只能查看自己的資料");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            result.put("success", true);
            result.put("message", "查詢使用者詳情成功");
            result.put("data", convertUserToMap(user));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢使用者詳情失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> createUser(Map<String, Object> userData, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 驗證必要欄位
            String username = (String) userData.get("username");
            String email = (String) userData.get("email");
            String password = (String) userData.get("password");
            
            if (username == null || email == null || password == null) {
                result.put("success", false);
                result.put("message", "使用者名稱、郵箱和密碼為必填欄位");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            // 檢查使用者名稱是否已存在
            if (userRepository.existsByUsername(username)) {
                result.put("success", false);
                result.put("message", "使用者名稱已存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            // 檢查郵箱是否已存在
            if (userRepository.existsByEmail(email)) {
                result.put("success", false);
                result.put("message", "郵箱已存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            // 檢查學號是否已存在
            String studentId = (String) userData.get("studentId");
            if (studentId != null && userRepository.existsByStudentId(studentId)) {
                result.put("success", false);
                result.put("message", "學號已存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            // 創建新使用者
            User newUser = User.builder()
                .username((String) userData.get("realName")) // 現在 username 存放姓名
                .email(email)
                .password(passwordEncoder.encode(password))
                .studentId(studentId) // 學號存在 studentId
                .department((String) userData.get("department"))
                .grade((String) userData.get("grade"))
                .avatar((String) userData.get("avatar"))
                .build();
            
            // 設置性別
            String genderStr = (String) userData.get("gender");
            if (genderStr != null) {
                try {
                    newUser.setGender(User.Gender.valueOf(genderStr));
                } catch (IllegalArgumentException e) {
                    result.put("success", false);
                    result.put("message", "無效的性別值，允許的值為: 男, 女, 其他");
                    result.put("timestamp", LocalDateTime.now().format(formatter));
                    return result;
                }
            }
            
            // 設置角色
            String roleStr = (String) userData.get("role");
            if (roleStr != null) {
                try {
                    newUser.setRole(User.Role.valueOf(roleStr.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    result.put("success", false);
                    result.put("message", "無效的角色值，允許的值為: USER, ADMIN");
                    result.put("timestamp", LocalDateTime.now().format(formatter));
                    return result;
                }
            } else {
                newUser.setRole(User.Role.USER); // 預設為一般使用者
            }
            
            User savedUser = userRepository.save(newUser);
            
            result.put("success", true);
            result.put("message", "使用者創建成功");
            result.put("data", convertUserToMap(savedUser));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "創建使用者失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> updateUser(Long id, Map<String, Object> userData, String currentUsername, String currentRole) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<User> userOpt = userRepository.findById(id);
            
            if (userOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "使用者不存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            User user = userOpt.get();
            
            // 檢查權限：非管理員只能更新自己的資料
            if (!"ADMIN".equals(currentRole) && !user.getUsername().equals(currentUsername)) {
                result.put("success", false);
                result.put("message", "權限不足，只能更新自己的資料");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            // 更新欄位
            if (userData.containsKey("email")) {
                String newEmail = (String) userData.get("email");
                if (newEmail != null && !newEmail.equals(user.getEmail())) {
                    if (userRepository.existsByEmail(newEmail)) {
                        result.put("success", false);
                        result.put("message", "郵箱已存在");
                        result.put("timestamp", LocalDateTime.now().format(formatter));
                        return result;
                    }
                    user.setEmail(newEmail);
                }
            }
            
            if (userData.containsKey("studentId")) {
                String newStudentId = (String) userData.get("studentId");
                if (newStudentId != null && !newStudentId.equals(user.getStudentId())) {
                    if (userRepository.existsByStudentId(newStudentId)) {
                        result.put("success", false);
                        result.put("message", "學號已存在");
                        result.put("timestamp", LocalDateTime.now().format(formatter));
                        return result;
                    }
                    user.setStudentId(newStudentId);
                }
            }
            
            if (userData.containsKey("realName")) {
                user.setUsername((String) userData.get("realName")); // 現在 username 存放姓名
            }
            
            if (userData.containsKey("department")) {
                user.setDepartment((String) userData.get("department"));
            }
            
            if (userData.containsKey("grade")) {
                user.setGrade((String) userData.get("grade"));
            }
            
            if (userData.containsKey("avatar")) {
                user.setAvatar((String) userData.get("avatar"));
            }
            
            if (userData.containsKey("gender")) {
                String genderStr = (String) userData.get("gender");
                if (genderStr != null) {
                    try {
                        user.setGender(User.Gender.valueOf(genderStr));
                    } catch (IllegalArgumentException e) {
                        result.put("success", false);
                        result.put("message", "無效的性別值，允許的值為: 男, 女, 其他");
                        result.put("timestamp", LocalDateTime.now().format(formatter));
                        return result;
                    }
                }
            }
            
            // 只有管理員可以更改角色
            if (userData.containsKey("role") && "ADMIN".equals(currentRole)) {
                String roleStr = (String) userData.get("role");
                if (roleStr != null) {
                    try {
                        user.setRole(User.Role.valueOf(roleStr.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        result.put("success", false);
                        result.put("message", "無效的角色值，允許的值為: USER, ADMIN");
                        result.put("timestamp", LocalDateTime.now().format(formatter));
                        return result;
                    }
                }
            }
            
            User updatedUser = userRepository.save(user);
            
            result.put("success", true);
            result.put("message", "使用者資料更新成功");
            result.put("data", convertUserToMap(updatedUser));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新使用者資料失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> deleteUser(Long id, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<User> userOpt = userRepository.findById(id);
            
            if (userOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "使用者不存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            User user = userOpt.get();
            
            // 防止管理員刪除自己
            if (user.getUsername().equals(currentUsername)) {
                result.put("success", false);
                result.put("message", "不能刪除自己");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            String deletedUsername = user.getUsername();
            userRepository.deleteById(id);
            
            result.put("success", true);
            result.put("message", "使用者刪除成功");
            result.put("data", Map.of(
                "deletedUserId", id,
                "deletedUsername", deletedUsername
            ));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "刪除使用者失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> resetUserPassword(Long id, Map<String, String> passwordData, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<User> userOpt = userRepository.findById(id);
            
            if (userOpt.isEmpty()) {
                result.put("success", false);
                result.put("message", "使用者不存在");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            String newPassword = passwordData.get("newPassword");
            if (newPassword == null || newPassword.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "新密碼不能為空");
                result.put("timestamp", LocalDateTime.now().format(formatter));
                return result;
            }
            
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            
            result.put("success", true);
            result.put("message", "密碼重設成功");
            result.put("data", Map.of(
                "userId", id,
                "username", user.getUsername()
            ));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "重設密碼失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> searchUsers(String keyword, String searchType, int page, int size, String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 根據搜尋類型進行查詢
            List<User> allUsers = userRepository.findAll();
            List<User> filteredUsers = allUsers.stream()
                .filter(user -> matchesSearchCriteria(user, keyword, searchType))
                .collect(Collectors.toList());
            
            // 手動分頁
            int start = page * size;
            int end = Math.min(start + size, filteredUsers.size());
            List<User> pagedUsers = start < filteredUsers.size() ? 
                                   filteredUsers.subList(start, end) : 
                                   new ArrayList<>();
            
            // 轉換為響應格式
            List<Map<String, Object>> users = pagedUsers.stream()
                .map(this::convertUserToMap)
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("message", "搜尋使用者成功");
            result.put("data", Map.of(
                "users", users,
                "totalElements", filteredUsers.size(),
                "totalPages", (int) Math.ceil((double) filteredUsers.size() / size),
                "currentPage", page,
                "size", size,
                "keyword", keyword,
                "searchType", searchType,
                "hasNext", end < filteredUsers.size(),
                "hasPrevious", page > 0
            ));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜尋使用者失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getUserStatistics(String currentUsername) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<User> allUsers = userRepository.findAll();
            
            // 總使用者數
            long totalUsers = allUsers.size();
            
            // 按角色統計
            Map<String, Long> roleStats = allUsers.stream()
                .collect(Collectors.groupingBy(
                    user -> user.getRole().name(),
                    Collectors.counting()
                ));
            
            // 按性別統計
            Map<String, Long> genderStats = allUsers.stream()
                .filter(user -> user.getGender() != null)
                .collect(Collectors.groupingBy(
                    user -> user.getGender().name(),
                    Collectors.counting()
                ));
            
            // 按系所統計
            Map<String, Long> departmentStats = allUsers.stream()
                .filter(user -> user.getDepartment() != null && !user.getDepartment().trim().isEmpty())
                .collect(Collectors.groupingBy(
                    User::getDepartment,
                    Collectors.counting()
                ));
            
            // 按年級統計
            Map<String, Long> gradeStats = allUsers.stream()
                .filter(user -> user.getGrade() != null && !user.getGrade().trim().isEmpty())
                .collect(Collectors.groupingBy(
                    User::getGrade,
                    Collectors.counting()
                ));
            
            // 最近註冊的使用者（最近30天）
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            long recentRegistrations = allUsers.stream()
                .filter(user -> user.getCreatedAt() != null && user.getCreatedAt().isAfter(thirtyDaysAgo))
                .count();
            
            result.put("success", true);
            result.put("message", "查詢使用者統計成功");
            result.put("data", Map.of(
                "totalUsers", totalUsers,
                "roleStatistics", roleStats,
                "genderStatistics", genderStats,
                "departmentStatistics", departmentStats,
                "gradeStatistics", gradeStats,
                "recentRegistrations", recentRegistrations,
                "statisticsGeneratedAt", LocalDateTime.now().format(formatter)
            ));
            result.put("timestamp", LocalDateTime.now().format(formatter));
            result.put("operator", currentUsername);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查詢使用者統計失敗: " + e.getMessage());
            result.put("timestamp", LocalDateTime.now().format(formatter));
        }
        
        return result;
    }

    @Override
    public boolean canAccessUser(String username, Long userId) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return false;
            }
            
            User targetUser = userOpt.get();
            return targetUser.getUsername().equals(username);
            
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 將User實體轉換為Map格式（排除敏感資訊）
     */
    private Map<String, Object> convertUserToMap(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("username", user.getStudentId()); // 對外顯示學號作為 username
        userMap.put("email", user.getEmail());
        userMap.put("studentId", user.getStudentId());
        userMap.put("realName", user.getUsername()); // 現在 username 存放真實姓名
        userMap.put("gender", user.getGender() != null ? user.getGender().name() : null);
        userMap.put("department", user.getDepartment());
        userMap.put("grade", user.getGrade());
        userMap.put("avatar", user.getAvatar());
        userMap.put("role", user.getRole().name());
        userMap.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().format(formatter) : null);
        userMap.put("updatedAt", user.getUpdatedAt() != null ? user.getUpdatedAt().format(formatter) : null);
        // 注意：不包含密碼
        return userMap;
    }

    /**
     * 檢查使用者是否匹配搜尋條件
     */
    private boolean matchesSearchCriteria(User user, String keyword, String searchType) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        
        String lowerKeyword = keyword.toLowerCase();
        
        switch (searchType.toLowerCase()) {
            case "username":
                return user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerKeyword);
            case "email":
                return user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerKeyword);
            case "studentid":
                return user.getStudentId() != null && user.getStudentId().toLowerCase().contains(lowerKeyword);
            case "realname":
                return user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerKeyword); // 現在 username 存放真實姓名
            case "department":
                return user.getDepartment() != null && user.getDepartment().toLowerCase().contains(lowerKeyword);
            case "all":
            default:
                return (user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerKeyword)) || // 搜尋姓名
                       (user.getEmail() != null && user.getEmail().toLowerCase().contains(lowerKeyword)) ||
                       (user.getStudentId() != null && user.getStudentId().toLowerCase().contains(lowerKeyword)) ||
                       (user.getDepartment() != null && user.getDepartment().toLowerCase().contains(lowerKeyword));
        }
    }
}
