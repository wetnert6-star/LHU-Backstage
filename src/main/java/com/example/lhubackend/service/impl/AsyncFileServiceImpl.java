package com.example.lhubackend.service.impl;

import com.example.lhubackend.service.AsyncFileService;
import com.example.lhubackend.util.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 異步檔案操作服務實作
 * 基於參考檔案中的 executor.execute() 模式
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncFileServiceImpl implements AsyncFileService {

    private final FileUtil fileUtil;

    @Override
    @Async("fileTaskExecutor")
    public void deleteFileAsync(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            log.warn("Attempted to delete empty file name");
            return;
        }

        try {
            boolean deleted = fileUtil.deleteFile(fileName);
            if (deleted) {
                log.info("異步刪除檔案成功: {}", fileName);
            } else {
                log.warn("異步刪除檔案失敗: {}", fileName);
            }
        } catch (Exception e) {
            log.error("異步刪除檔案時發生錯誤: {}", fileName, e);
        }
    }

    @Override
    @Async("fileTaskExecutor")
    public void deleteFilesAsync(List<String> fileNames) {
        if (fileNames == null || fileNames.isEmpty()) {
            log.warn("Attempted to delete empty file list");
            return;
        }

        log.info("開始異步刪除 {} 個檔案", fileNames.size());
        int successCount = 0;
        int failCount = 0;

        for (String fileName : fileNames) {
            if (fileName != null && !fileName.trim().isEmpty()) {
                try {
                    boolean deleted = fileUtil.deleteFile(fileName);
                    if (deleted) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                    log.error("異步刪除檔案時發生錯誤: {}", fileName, e);
                }
            }
        }

        log.info("異步刪除檔案完成 - 成功: {}, 失敗: {}", successCount, failCount);
    }

    @Override
    @Async("fileTaskExecutor")
    public void replaceFileAsync(String oldFileName, String newFileName) {
        if (oldFileName == null || oldFileName.trim().isEmpty()) {
            log.debug("No old file to delete, only keeping new file: {}", newFileName);
            return;
        }

        if (newFileName != null && oldFileName.equals(newFileName)) {
            log.debug("Old and new file names are the same, no deletion needed: {}", oldFileName);
            return;
        }

        try {
            boolean deleted = fileUtil.deleteFile(oldFileName);
            if (deleted) {
                log.info("異步替換檔案成功 - 已刪除舊檔案: {}, 保留新檔案: {}", oldFileName, newFileName);
            } else {
                log.warn("異步替換檔案 - 舊檔案刪除失敗: {}, 新檔案: {}", oldFileName, newFileName);
            }
        } catch (Exception e) {
            log.error("異步替換檔案時發生錯誤 - 舊檔案: {}, 新檔案: {}", oldFileName, newFileName, e);
        }
    }
}
