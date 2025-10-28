package com.example.lhubackend.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 檔案處理服務接口
 */
public interface FileService {

    /**
     * 上傳檔案
     */
    String uploadFile(MultipartFile file);

    /**
     * 刪除檔案
     */
    void deleteFile(String fileName);

    /**
     * 獲取檔案URL
     */
    String getFileUrl(String fileName);

    /**
     * 檢查檔案是否存在
     */
    boolean fileExists(String fileName);

    /**
     * 將檔案轉換為Base64
     */
    String convertFileToBase64(String fileName);

    /**
     * 將Base64儲存為檔案
     */
    String saveBase64AsFile(String base64Data, String originalFileName);

    /**
     * 獲取檔案大小
     */
    long getFileSize(String fileName);

    /**
     * 驗證檔案類型
     */
    boolean isValidImageFile(MultipartFile file);

    /**
     * 生成唯一檔案名
     */
    String generateUniqueFileName(String originalFileName);
}
