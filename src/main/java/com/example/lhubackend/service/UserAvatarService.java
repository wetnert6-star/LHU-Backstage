package com.example.lhubackend.service;

import com.example.lhubackend.dto.response.AvatarResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

/**
 * 使用者頭像服務
 * 基於參考檔案 ProfileServiceImpl 建立
 */
public interface UserAvatarService {

    /**
     * 更新使用者頭像
     * @param userAccount 使用者帳號
     * @param file 頭像檔案
     * @return 更新結果
     */
    String updateAvatar(String userAccount, MultipartFile file);

    /**
     * 獲取使用者頭像
     * @param userAccount 使用者帳號
     * @return 頭像資料 (Base64 data URL)
     */
    AvatarResponse getAvatar(String userAccount);

    /**
     * 批量獲取使用者頭像
     * @param userIds 使用者ID集合
     * @return 使用者ID對應頭像的Map
     */
    Map<Long, String> getAvatarsByUserIds(Set<Long> userIds);

    /**
     * 刪除使用者頭像
     * @param userAccount 使用者帳號
     * @return 是否刪除成功
     */
    boolean deleteAvatar(String userAccount);
}
