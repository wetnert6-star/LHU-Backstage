package com.example.lhubackend.controller;

import com.example.lhubackend.entity.User;
import com.example.lhubackend.repository.UserRepository;
import com.example.lhubackend.service.QRCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Student QR Code", description = "學生 QR Code 管理 API")
public class StudentQRCodeController {

    private final UserRepository userRepository;
    private final QRCodeService qrCodeService;

    @PostMapping("/{id}/qrcode")
    @Operation(summary = "生成學生 QR Code", description = "為指定學生生成專屬的 QR Code")
    public ResponseEntity<Map<String, Object>> generateStudentQRCode(
            @Parameter(description = "學生 ID") @PathVariable Long id) {
        
        try {
            // 查詢學生
            User student = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("學生不存在"));

            // 生成簽章
            String signature = qrCodeService.generateSignature(student.getStudentId());

            // 生成 QR Code 圖片
            qrCodeService.generateQRCodeImage(
                    student.getStudentId(), 
                    signature, 
                    300, 
                    300
            );

            // 更新 User 資料
            String qrCodeUrl = "/api/students/" + id + "/qrcode";
            student.setQrcodeUrl(qrCodeUrl);
            student.setQrcodeSignature(signature);
            userRepository.save(student);

            // 回傳結果
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "QR Code 生成成功");
            response.put("data", Map.of(
                    "studentId", student.getStudentId(),
                    "qrcodeUrl", qrCodeUrl,
                    "signature", signature
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "QR Code 生成失敗: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/{id}/qrcode")
    @Operation(summary = "取得學生 QR Code 圖片", description = "取得指定學生的 QR Code 圖片")
    public ResponseEntity<Resource> getStudentQRCode(
            @Parameter(description = "學生 ID") @PathVariable Long id) {
        
        try {
            // 查詢學生
            User student = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("學生不存在"));

            if (student.getQrcodeUrl() == null || student.getQrcodeSignature() == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            // 取得 QR Code 檔案
            String fileName = student.getStudentId() + "_qrcode.png";
            File qrCodeFile = new File("uploads/qrcodes/" + fileName);

            if (!qrCodeFile.exists()) {
                // 如果檔案不存在,重新生成
                qrCodeFile = qrCodeService.generateQRCodeImage(
                        student.getStudentId(),
                        student.getQrcodeSignature(),
                        300,
                        300
                );
            }

            Resource resource = new FileSystemResource(qrCodeFile);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "inline; filename=\"" + student.getStudentId() + "_qrcode.png\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/verify")
    @Operation(summary = "驗證掃描結果", description = "驗證掃描 QR Code 後的學號和簽章")
    public ResponseEntity<Map<String, Object>> verifyQRCode(
            @Parameter(description = "學號") @RequestParam String sid,
            @Parameter(description = "簽章") @RequestParam String sig) {
        
        Map<String, Object> response = new HashMap<>();

        try {
            // 驗證簽章
            boolean isValid = qrCodeService.verifySignature(sid, sig);

            if (!isValid) {
                response.put("success", false);
                response.put("valid", false);
                response.put("message", "QR Code 簽章無效");
                return ResponseEntity.ok(response);
            }

            // 查詢學生資料
            User student = userRepository.findByStudentId(sid)
                    .orElse(null);

            if (student == null) {
                response.put("success", false);
                response.put("valid", false);
                response.put("message", "學生不存在");
                return ResponseEntity.ok(response);
            }

            // 驗證成功,回傳學生資訊
            response.put("success", true);
            response.put("valid", true);
            response.put("message", "驗證成功");
            response.put("data", Map.of(
                    "studentId", student.getStudentId(),
                    "username", student.getUsername(),
                    "email", student.getEmail(),
                    "department", student.getDepartment() != null ? student.getDepartment() : "",
                    "grade", student.getGrade() != null ? student.getGrade() : ""
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("valid", false);
            response.put("message", "驗證失敗: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
