package com.example.lhubackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/database")
@Tag(name = "數據庫管理", description = "數據庫連接和資訊管理 API")
@SecurityRequirement(name = "bearerAuth")
public class DatabaseController {

    @Autowired
    private DataSource dataSource;

    @Operation(summary = "獲取數據庫資訊", description = "獲取數據庫的基本資訊，包括產品名稱、版本等")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功獲取數據庫資訊")
    })
    @GetMapping("/info")
    public Map<String, Object> getDatabaseInfo() {
        Map<String, Object> info = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            info.put("databaseProductName", metaData.getDatabaseProductName());
            info.put("databaseProductVersion", metaData.getDatabaseProductVersion());
            info.put("driverName", metaData.getDriverName());
            info.put("driverVersion", metaData.getDriverVersion());
            info.put("url", metaData.getURL());
            info.put("userName", metaData.getUserName());
            info.put("connectionStatus", "Connected");
            
        } catch (Exception e) {
            info.put("connectionStatus", "Failed");
            info.put("error", e.getMessage());
        }
        
        return info;
    }

    @Operation(summary = "測試數據庫連接", description = "測試數據庫連接是否正常")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "連接測試完成")
    })
    @GetMapping("/test")
    public Map<String, String> testConnection() {
        Map<String, String> result = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            if (connection != null && !connection.isClosed()) {
                result.put("status", "SUCCESS");
                result.put("message", "Database connection is working!");
            } else {
                result.put("status", "FAILED");
                result.put("message", "Connection is null or closed");
            }
        } catch (Exception e) {
            result.put("status", "FAILED");
            result.put("message", "Connection failed: " + e.getMessage());
        }
        
        return result;
    }
}
