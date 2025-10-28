package com.example.lhubackend.service.impl;

import com.example.lhubackend.config.FileUploadConfig;
import com.example.lhubackend.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

/**
 * 檔案服務實現類
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileUploadConfig fileUploadConfig;

    // 支持的圖片格式
    private static final String[] ALLOWED_IMAGE_TYPES = {
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    };

    // 最大檔案大小 (5MB)
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            // 驗證檔案
            validateFile(file);

            // 確保上傳目錄存在
            ensureUploadDirectoryExists();

            // 生成唯一檔案名
            String uniqueFileName = generateUniqueFileName(file.getOriginalFilename());

            // 建立檔案路徑
            Path filePath = Paths.get(fileUploadConfig.getUploadDir(), uniqueFileName);

            // 保存檔案
            Files.copy(file.getInputStream(), filePath);

            log.info("檔案上傳成功：{}", uniqueFileName);
            return uniqueFileName;

        } catch (IOException e) {
            log.error("檔案上傳失敗", e);
            throw new RuntimeException("檔案上傳失敗", e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        try {
            if (!StringUtils.hasText(fileName)) {
                return;
            }

            Path filePath = Paths.get(fileUploadConfig.getUploadDir(), fileName);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("檔案刪除成功：{}", fileName);
            } else {
                log.warn("要刪除的檔案不存在：{}", fileName);
            }
        } catch (IOException e) {
            log.error("檔案刪除失敗：{}", fileName, e);
            throw new RuntimeException("檔案刪除失敗", e);
        }
    }

    @Override
    public String getFileUrl(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return null;
        }
        return fileUploadConfig.getFileUrl(fileName);
    }

    @Override
    public boolean fileExists(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return false;
        }
    Path filePath = Paths.get(fileUploadConfig.getUploadDir(), fileName);
        return Files.exists(filePath);
    }

    @Override
    public String convertFileToBase64(String fileName) {
        try {
            if (!StringUtils.hasText(fileName)) {
                return null;
            }

            Path filePath = Paths.get(fileUploadConfig.getUploadDir(), fileName);
            if (!Files.exists(filePath)) {
                log.warn("要轉換的檔案不存在：{}", fileName);
                return null;
            }

            byte[] fileContent = Files.readAllBytes(filePath);
            String base64 = Base64.getEncoder().encodeToString(fileContent);

            log.info("檔案轉換為Base64成功：{}", fileName);
            return base64;

        } catch (IOException e) {
            log.error("檔案轉換為Base64失敗：{}", fileName, e);
            throw new RuntimeException("檔案轉換失敗", e);
        }
    }

    @Override
    public String saveBase64AsFile(String base64Data, String originalFileName) {
        try {
            if (!StringUtils.hasText(base64Data)) {
                throw new IllegalArgumentException("Base64數據不能為空");
            }

            // 解碼Base64數據
            byte[] decodedBytes = Base64.getDecoder().decode(base64Data);

            // 確保上傳目錄存在
            ensureUploadDirectoryExists();

            // 生成唯一檔案名
            String uniqueFileName = generateUniqueFileName(originalFileName);

            // 建立檔案路徑
            Path filePath = Paths.get(fileUploadConfig.getUploadDir(), uniqueFileName);

            // 保存檔案
            Files.write(filePath, decodedBytes);

            log.info("Base64檔案保存成功：{}", uniqueFileName);
            return uniqueFileName;

        } catch (IOException e) {
            log.error("Base64檔案保存失敗", e);
            throw new RuntimeException("檔案保存失敗", e);
        }
    }

    @Override
    public long getFileSize(String fileName) {
        try {
            if (!StringUtils.hasText(fileName)) {
                return 0;
            }

            Path filePath = Paths.get(fileUploadConfig.getUploadDir(), fileName);
            if (Files.exists(filePath)) {
                return Files.size(filePath);
            }
            return 0;
        } catch (IOException e) {
            log.error("獲取檔案大小失敗：{}", fileName, e);
            return 0;
        }
    }

    @Override
    public boolean isValidImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }

        for (String allowedType : ALLOWED_IMAGE_TYPES) {
            if (allowedType.equalsIgnoreCase(contentType)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String generateUniqueFileName(String originalFileName) {
        if (!StringUtils.hasText(originalFileName)) {
            originalFileName = "unknown";
        }

        // 獲取檔案擴展名
        String extension = "";
        int lastDotIndex = originalFileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = originalFileName.substring(lastDotIndex);
        }

        // 生成唯一檔案名：時間戳 + UUID + 擴展名
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        return timestamp + "_" + uuid + extension;
    }

    // ========== 私有輔助方法 ==========

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("檔案不能為空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("檔案大小不能超過5MB");
        }

        if (!isValidImageFile(file)) {
            throw new IllegalArgumentException("不支持的檔案格式，僅支持圖片檔案");
        }
    }

    private void ensureUploadDirectoryExists() {
        try {
            Path uploadDir = Paths.get(fileUploadConfig.getUploadDir());
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
                log.info("創建上傳目錄：{}", fileUploadConfig.getUploadDir());
            }
        } catch (IOException e) {
            log.error("創建上傳目錄失敗：{}", fileUploadConfig.getUploadDir(), e);
            throw new RuntimeException("創建上傳目錄失敗", e);
        }
    }
}
