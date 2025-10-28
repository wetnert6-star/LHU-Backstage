package com.example.lhubackend.service;

import java.util.List;

/**
 * 異步檔案操作服務
 * 處理檔案刪除等非同步操作
 */
public interface AsyncFileService {

    /**
     * 異步刪除單個檔案
     * @param fileName 要刪除的檔案名稱
     */
    void deleteFileAsync(String fileName);

    /**
     * 異步刪除多個檔案
     * @param fileNames 要刪除的檔案名稱列表
     */
    void deleteFilesAsync(List<String> fileNames);

    /**
     * 異步刪除舊檔案並保留新檔案
     * @param oldFileName 舊檔案名稱
     * @param newFileName 新檔案名稱
     */
    void replaceFileAsync(String oldFileName, String newFileName);
}
