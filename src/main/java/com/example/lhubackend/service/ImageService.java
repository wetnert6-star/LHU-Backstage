package com.example.lhubackend.service;

import java.util.List;
import java.util.Map;

/**
 * 圖片處理服務介面
 * 提供統一的圖片讀取、轉換和管理功能
 */
public interface ImageService {

    /**
     * 獲取圖片的 Base64 data URL
     * @param imageName 圖片檔案名稱
     * @return Base64 格式的 data URL，格式：data:image/...;base64,xxx
     */
    String getImageAsDataUrl(String imageName);

    /**
     * 獲取多個圖片的 Base64 data URL
     * @param imageNames 圖片檔案名稱列表
     * @return 檔案名稱對應 data URL 的 Map
     */
    Map<String, String> getImagesAsDataUrls(List<String> imageNames);

    /**
     * 獲取圖片的完整存取 URL
     * @param imageName 圖片檔案名稱
     * @return 完整的 HTTP URL
     */
    String getImageUrl(String imageName);

    /**
     * 獲取多個圖片的完整存取 URL
     * @param imageNames 圖片檔案名稱列表
     * @return 檔案名稱對應 URL 的 Map
     */
    Map<String, String> getImageUrls(List<String> imageNames);

    /**
     * 檢查圖片檔案是否存在
     * @param imageName 圖片檔案名稱
     * @return 檔案是否存在
     */
    boolean imageExists(String imageName);

    /**
     * 獲取圖片的 MIME 類型
     * @param imageName 圖片檔案名稱
     * @return MIME 類型字串
     */
    String getImageMimeType(String imageName);
}
