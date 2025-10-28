package com.example.lhubackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "系統基礎", description = "系統基礎功能 API")
public class HelloController {

    @Operation(summary = "系統歡迎訊息", description = "獲取系統版本和歡迎訊息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功獲取系統資訊")
    })
    @GetMapping("/hello")
    public Map<String, Object> hello() {
        return Map.of(
            "message", "Hello from Spring Boot 3.4!",
            "timestamp", LocalDateTime.now(),
            "version", "1.0.0"
        );
    }

    @Operation(summary = "系統健康檢查", description = "檢查系統運行狀態")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "系統運行正常")
    })
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
