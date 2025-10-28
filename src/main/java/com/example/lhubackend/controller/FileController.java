package com.example.lhubackend.controller;

import com.example.lhubackend.dto.response.ApiResponse;
import com.example.lhubackend.util.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = {"http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:8087", "http://127.0.0.1:8087"}, allowedHeaders = "*", allowCredentials = "true")
public class FileController {

    private final FileUtil fileUtil;

    /**
     * 上傳單個文件
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadFile(
            @RequestParam("file") MultipartFile file) {
        try {
            Map<String, String> result = fileUtil.uploadFile(file);
            log.info("文件上傳成功: {}", result.get("newFileName")); // 與參考檔案一致
            return ResponseEntity.ok(ApiResponse.success("文件上傳成功", result));
        } catch (IllegalArgumentException e) {
            log.error("文件上傳參數錯誤: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("文件上傳失敗", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("文件上傳失敗：" + e.getMessage()));
        }
    }

    /**
     * 上傳多個文件
     */
    @PostMapping("/upload-multiple")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> uploadFiles(
            @RequestParam("files") List<MultipartFile> files) {
        try {
            List<Map<String, String>> results = fileUtil.uploadFiles(files);
            log.info("批量文件上傳成功，共 {} 個文件", results.size());
            return ResponseEntity.ok(ApiResponse.success("文件上傳成功", results));
        } catch (IllegalArgumentException e) {
            log.error("文件上傳參數錯誤: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("批量文件上傳失敗", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("文件上傳失敗：" + e.getMessage()));
        }
    }

    /**
     * 刪除文件
     */
    @DeleteMapping("/{fileName}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable String fileName) {
        try {
            boolean deleted = fileUtil.deleteFile(fileName);
            if (deleted) {
                log.info("文件刪除成功: {}", fileName);
                return ResponseEntity.ok(ApiResponse.success("文件刪除成功", null));
            } else {
                log.warn("文件刪除失敗，文件可能不存在: {}", fileName);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("文件刪除失敗，文件可能不存在"));
            }
        } catch (Exception e) {
            log.error("文件刪除失敗: {}", fileName, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("文件刪除失敗：" + e.getMessage()));
        }
    }

    /**
     * 獲取圖片的 Base64 數據
     */
    @GetMapping("/image/{fileName}")
    public ResponseEntity<ApiResponse<String>> getImageBase64(@PathVariable String fileName) {
        try {
            String base64Data = fileUtil.getImageBase64(fileName);
            if (base64Data != null) {
                log.info("圖片 Base64 數據獲取成功: {}", fileName);
                return ResponseEntity.ok(ApiResponse.success("圖片獲取成功", base64Data));
            } else {
                log.warn("圖片文件不存在或不是有效的圖片: {}", fileName);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("獲取圖片 Base64 數據失敗: {}", fileName, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("獲取圖片失敗：" + e.getMessage()));
        }
    }

    /**
     * 檢查文件是否存在
     */
    @GetMapping("/exists/{fileName}")
    public ResponseEntity<ApiResponse<Boolean>> fileExists(@PathVariable String fileName) {
        try {
            boolean exists = fileUtil.fileExists(fileName);
            return ResponseEntity.ok(ApiResponse.success("檢查完成", exists));
        } catch (Exception e) {
            log.error("檢查文件存在性失敗: {}", fileName, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("檢查失敗：" + e.getMessage()));
        }
    }
}
