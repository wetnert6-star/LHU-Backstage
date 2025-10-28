package com.example.lhubackend.service.impl;

import com.example.lhubackend.config.FileUploadConfig;
import com.example.lhubackend.service.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 圖片處理服務實作
 * 基於參考檔案 ProfileServiceImpl.getItemImage() 方法建立
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final FileUploadConfig fileUploadConfig;
    private final ResourceLoader resourceLoader;

    @Override
    public String getImageAsDataUrl(String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            return null;
        }

        try {
            // 使用 ResourceLoader 載入檔案資源
            org.springframework.core.io.Resource resource = resourceLoader.getResource(
                    "file:" + fileUploadConfig.getUploadDir() + File.separator + imageName);
            
            if (resource.exists()) {
                String contentType = getImageMimeType(imageName);
                
                // 將資源轉換為 Base64 編碼的字串
                byte[] bytes = readAllBytes(resource.getInputStream());
                String base64Image = Base64.getEncoder().encodeToString(bytes);
                
                // 創建可以直接在 HTML 的 img 標籤中使用的 data URL
                String dataUrl = "data:" + contentType + ";base64," + base64Image;
                
                log.debug("Successfully converted image to data URL: {}", imageName);
                return dataUrl;
            } else {
                log.warn("Image file not found: {}", imageName);
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to convert image to data URL: {}", imageName, e);
            return null;
        }
    }

    @Override
    public Map<String, String> getImagesAsDataUrls(List<String> imageNames) {
        if (imageNames == null || imageNames.isEmpty()) {
            return new HashMap<>();
        }

        return imageNames.stream()
                .filter(Objects::nonNull)
                .filter(name -> !name.trim().isEmpty())
                .collect(Collectors.toMap(
                        imageName -> imageName,
                        this::getImageAsDataUrl,
                        (existing, replacement) -> existing,
                        HashMap::new
                ))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() != null)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    @Override
    public String getImageUrl(String imageName) {
        return fileUploadConfig.getFileUrl(imageName);
    }

    @Override
    public Map<String, String> getImageUrls(List<String> imageNames) {
        if (imageNames == null || imageNames.isEmpty()) {
            return new HashMap<>();
        }

        return imageNames.stream()
                .filter(Objects::nonNull)
                .filter(name -> !name.trim().isEmpty())
                .collect(Collectors.toMap(
                        imageName -> imageName,
                        this::getImageUrl,
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public boolean imageExists(String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            return false;
        }

        try {
            File file = new File(fileUploadConfig.getUploadDir(), imageName);
            return file.exists() && file.isFile();
        } catch (Exception e) {
            log.error("Error checking image existence: {}", imageName, e);
            return false;
        }
    }

    @Override
    public String getImageMimeType(String imageName) {
        if (imageName == null || imageName.isEmpty()) {
            return MediaType.APPLICATION_OCTET_STREAM.toString();
        }

        String extension = getFileExtension(imageName).toLowerCase();
        switch (extension) {
            case ".jpg":
            case ".jpeg":
                return MediaType.IMAGE_JPEG.toString();
            case ".png":
                return MediaType.IMAGE_PNG.toString();
            case ".gif":
                return MediaType.IMAGE_GIF.toString();
            case ".bmp":
                return "image/bmp";
            case ".webp":
                return "image/webp";
            default:
                return MediaType.APPLICATION_OCTET_STREAM.toString();
        }
    }

    /**
     * 獲取檔案副檔名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex);
    }

    /**
     * 讀取 InputStream 中的所有位元組
     */
    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[8192];
        List<Byte> bytes = new ArrayList<>();
        int bytesRead;
        
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            for (int i = 0; i < bytesRead; i++) {
                bytes.add(buffer[i]);
            }
        }
        
        byte[] result = new byte[bytes.size()];
        for (int i = 0; i < bytes.size(); i++) {
            result[i] = bytes.get(i);
        }
        
        return result;
    }
}
