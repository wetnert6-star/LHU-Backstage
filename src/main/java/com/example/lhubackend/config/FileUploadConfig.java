package com.example.lhubackend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 檔案上傳配置類別
 * 統一管理所有檔案上傳相關的配置項目
 */
@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {

    /**
     * 檔案上傳目錄
     */
    private String dir;

    /**
     * 基礎 URL
     */
    private String baseUrl = "http://localhost:8087";

    /**
     * URL 路徑
     */
    private String urlPath = "/uploads";

    /**
     * 獲取上傳目錄（為了向後相容性）
     */
    public String getUploadDir() {
        return dir;
    }

    /**
     * 獲取文件的完整訪問 URL
     */
    public String getFileUrl(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        return baseUrl + urlPath + "/" + fileName;
    }

    /**
     * 從 URL 中提取文件名
     */
    public String extractFileName(String fileUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            return null;
        }
        
        if (fileUrl.contains("/")) {
            return fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        }
        
        return fileUrl;
    }
}
