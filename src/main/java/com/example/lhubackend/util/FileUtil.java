package com.example.lhubackend.util;

import com.example.lhubackend.config.FileUploadConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileUtil {

    private final FileUploadConfig fileUploadConfig;
    
    // 允許的圖片類型
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    );
    
    // 允許的文件擴展名
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"
    );

    /**
     * 上傳單個文件
     */
    public Map<String, String> uploadFile(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("文件不能為空");
        }

        // 驗證文件類型
        validateFileType(multipartFile);

        String originalFileName = multipartFile.getOriginalFilename();
        String uuid = UUID.randomUUID().toString();
        String suffix = getFileExtension(originalFileName);
        String newFileName = uuid + suffix;

        // 創建上傳目錄
        File uploadDir = new File(fileUploadConfig.getUploadDir());
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                throw new RuntimeException("無法創建上傳目錄: " + uploadDir.getAbsolutePath());
            }
        }

        try {
            // 保存文件
            File targetFile = new File(uploadDir, newFileName);
            multipartFile.transferTo(targetFile);
            
            log.info("文件上傳成功: {} -> {}", originalFileName, newFileName);
            
            // 返回結果與參考檔案一致
            Map<String, String> result = new HashMap<>();
            result.put("originName", originalFileName); // 與參考檔案一致
            result.put("newFileName", newFileName);     // 與參考檔案一致
            
            return result;
            
        } catch (IOException e) {
            log.error("文件上傳失敗: {}", originalFileName, e);
            throw new RuntimeException("文件上傳失敗: " + e.getMessage());
        }
    }

    /**
     * 上傳多個文件
     */
    public List<Map<String, String>> uploadFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, String>> results = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                results.add(uploadFile(file));
            }
        }
        return results;
    }

    /**
     * 刪除文件
     */
    public boolean deleteFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }

        // 從完整路徑中提取文件名
        if (fileName.contains("/")) {
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        }

        File file = new File(fileUploadConfig.getUploadDir(), fileName);
        if (file.exists() && file.isFile()) {
            boolean deleted = file.delete();
            if (deleted) {
                log.info("文件刪除成功: {}", fileName);
            } else {
                log.warn("文件刪除失敗: {}", fileName);
            }
            return deleted;
        }
        
        log.warn("要刪除的文件不存在: {}", fileName);
        return false;
    }

    /**
     * 刪除多個文件
     */
    public void deleteFiles(List<String> fileNames) {
        if (fileNames != null && !fileNames.isEmpty()) {
            for (String fileName : fileNames) {
                deleteFile(fileName);
            }
        }
    }

    /**
     * 驗證文件類型
     */
    private void validateFileType(MultipartFile file) {
        String contentType = file.getContentType();
        String originalFileName = file.getOriginalFilename();

        // 檢查 MIME 類型
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("不支援的文件類型: " + contentType);
        }

        // 檢查文件擴展名
        String extension = getFileExtension(originalFileName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("不支援的文件擴展名: " + extension);
        }

        // 檢查文件大小 (20MB)
        if (file.getSize() > 20 * 1024 * 1024) {
            throw new IllegalArgumentException("文件大小不能超過 20MB");
        }
    }

    /**
     * 獲取文件擴展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return ".png"; // 默認擴展名
        }
        
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return ".png"; // 默認擴展名
        }
        
        return fileName.substring(lastDotIndex);
    }

    /**
     * 獲取圖片文件的 Base64 數據
     */
    public String getImageBase64(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }

        // 從完整路徑中提取文件名
        if (fileName.contains("/")) {
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        }

        File file = new File(fileUploadConfig.getUploadDir(), fileName);
        if (!file.exists() || !file.isFile()) {
            log.warn("圖片文件不存在: {}", fileName);
            return null;
        }

        // 檢查是否為圖片文件
        String extension = getFileExtension(fileName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            log.warn("文件不是有效的圖片格式: {}", fileName);
            return null;
        }

        try {
            byte[] fileBytes = java.nio.file.Files.readAllBytes(file.toPath());
            String mimeType = getMimeType(extension);
            String base64Data = java.util.Base64.getEncoder().encodeToString(fileBytes);
            return "data:" + mimeType + ";base64," + base64Data;
        } catch (IOException e) {
            log.error("讀取圖片文件失敗: {}", fileName, e);
            return null;
        }
    }

    /**
     * 根據文件擴展名獲取 MIME 類型
     */
    private String getMimeType(String extension) {
        return switch (extension) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".gif" -> "image/gif";
            case ".bmp" -> "image/bmp";
            case ".webp" -> "image/webp";
            default -> "image/jpeg"; // 默認值
        };
    }

    /**
     * 檢查文件是否存在
     */
    public boolean fileExists(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }

        if (fileName.contains("/")) {
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        }

        File file = new File(fileUploadConfig.getUploadDir(), fileName);
        return file.exists() && file.isFile();
    }
}
