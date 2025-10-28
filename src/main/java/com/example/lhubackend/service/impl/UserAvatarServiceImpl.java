package com.example.lhubackend.service.impl;

import com.example.lhubackend.dto.response.AvatarResponse;
import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.AsyncFileService;
import com.example.lhubackend.service.ImageService;
import com.example.lhubackend.service.UserAvatarService;
import com.example.lhubackend.service.UserService;
import com.example.lhubackend.util.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 使用者頭像服務實作
 * 基於參考檔案 ProfileServiceImpl 建立
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAvatarServiceImpl implements UserAvatarService {

    private final FileUtil fileUtil;
    private final UserService userService;
    private final UserRepository userRepository;
    private final AsyncFileService asyncFileService;
    private final ImageService imageService;

    @Override
    @Transactional
    public String updateAvatar(String userAccount, MultipartFile file) {
        try {
            // 1、獲取到上傳文件訪問路徑以及原文件名
            Map<String, String> fileMap = fileUtil.uploadFile(file);
            String newFileName = fileMap.get("newFileName"); // 與參考檔案一致

            // 比較頭像是否有改變
            User user = userService.findByUsername(userAccount);
            if (user != null) {
                String originalAvatar = user.getAvatar();
                
                // 異步刪除舊頭像
                if (originalAvatar != null && !originalAvatar.equals(newFileName)) {
                    asyncFileService.deleteFileAsync(originalAvatar);
                }

                // 更新頭像
                user.setAvatar(newFileName);
                userRepository.save(user);

                log.info("頭像更新成功 - 使用者: {}, 新檔案: {}", userAccount, newFileName);
                return newFileName;
            }

            log.error("找不到使用者: {}", userAccount);
            return null;

        } catch (Exception e) {
            log.error("頭像上傳失敗 - 使用者: {}", userAccount, e);
            throw new RuntimeException("頭像上傳失敗: " + e.getMessage());
        }
    }

    @Override
    public AvatarResponse getAvatar(String userAccount) {
        User user = userService.findByUsername(userAccount);
        if (user != null && StringUtils.hasText(user.getAvatar())) {
            String avatarFileName = user.getAvatar();
            String dataUrl = imageService.getImageAsDataUrl(avatarFileName);
            
            if (dataUrl != null) {
                log.debug("成功獲取使用者頭像: {}", userAccount);
                return new AvatarResponse(dataUrl);
            }
        }
        
        log.debug("使用者沒有頭像或頭像檔案不存在: {}", userAccount);
        return new AvatarResponse(null);
    }

    @Override
    public Map<Long, String> getAvatarsByUserIds(Set<Long> userIds) {
        Map<Long, String> avatarMap = new HashMap<>();
        
        for (Long userId : userIds) {
            try {
                User user = userService.findById(userId);
                if (user != null && StringUtils.hasText(user.getAvatar())) {
                    String avatarFileName = user.getAvatar();
                    String dataUrl = imageService.getImageAsDataUrl(avatarFileName);
                    
                    if (dataUrl != null) {
                        avatarMap.put(userId, dataUrl);
                    }
                }
            } catch (Exception e) {
                // 記錄錯誤但繼續處理其他使用者
                log.error("獲取使用者 {} 的頭像失敗", userId, e);
            }
        }
        
        log.debug("批量獲取頭像完成 - 請求: {}, 成功: {}", userIds.size(), avatarMap.size());
        return avatarMap;
    }

    @Override
    @Transactional
    public boolean deleteAvatar(String userAccount) {
        try {
            User user = userService.findByUsername(userAccount);
            if (user != null && StringUtils.hasText(user.getAvatar())) {
                String avatarFileName = user.getAvatar();
                
                // 清除資料庫中的頭像記錄
                user.setAvatar(null);
                userRepository.save(user);
                
                // 異步刪除檔案
                asyncFileService.deleteFileAsync(avatarFileName);
                
                log.info("頭像刪除成功 - 使用者: {}, 檔案: {}", userAccount, avatarFileName);
                return true;
            }
            
            log.debug("使用者沒有頭像可刪除: {}", userAccount);
            return true; // 沒有頭像也算成功
            
        } catch (Exception e) {
            log.error("頭像刪除失敗 - 使用者: {}", userAccount, e);
            return false;
        }
    }
}
