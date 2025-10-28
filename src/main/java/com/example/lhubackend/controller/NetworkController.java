package com.example.lhubackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.*;

@RestController
@RequestMapping("/api/network")
@CrossOrigin(originPatterns = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
@Tag(name = "網路資訊管理", description = "網路連接和系統資訊相關 API")
@SecurityRequirement(name = "bearerAuth")
public class NetworkController {

    @Operation(summary = "獲取網路資訊", description = "獲取服務器和客戶端的詳細網路資訊，包括 IP 地址、主機名等")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功獲取網路資訊"),
        @ApiResponse(responseCode = "400", description = "獲取網路資訊失敗")
    })
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getNetworkInfo(HttpServletRequest request) {
        try {
            Map<String, Object> info = new HashMap<>();
            
            // 服務器資訊
            InetAddress localhost = InetAddress.getLocalHost();
            info.put("serverIP", localhost.getHostAddress());
            info.put("serverHostname", localhost.getHostName());
            
            // 獲取所有網路介面 IP (包含 VPN)
            List<String> allIPs = new ArrayList<>();
            try {
                NetworkInterface.getNetworkInterfaces().asIterator().forEachRemaining(ni -> {
                    try {
                        if (ni != null && !ni.isLoopback() && ni.isUp()) {
                            ni.getInetAddresses().asIterator().forEachRemaining(addr -> {
                                if (!addr.isLoopbackAddress() && addr.isSiteLocalAddress()) {
                                    allIPs.add(addr.getHostAddress());
                                }
                            });
                        }
                    } catch (Exception e) {
                        // 忽略單個網路介面的錯誤
                    }
                });
            } catch (Exception e) {
                allIPs.add("Unable to detect network interfaces: " + e.getMessage());
            }
            info.put("allServerIPs", allIPs);
            
            // 客戶端資訊
            info.put("clientIP", getClientIpAddress(request));
            info.put("userAgent", request.getHeader("User-Agent"));
            
            // 請求資訊
            info.put("requestURL", request.getRequestURL().toString());
            info.put("serverPort", request.getServerPort());
            info.put("remoteHost", request.getRemoteHost());
            info.put("remotePort", request.getRemotePort());
            
            // VPN 檢測
            info.put("possibleVPNConnection", isPossibleVPNConnection(request));
            
            return ResponseEntity.ok(info);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @Operation(summary = "測試網路連接", description = "測試後端服務是否正常運行")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "連接正常")
    })
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testConnection() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "Backend is running!");
        result.put("timestamp", new Date());
        result.put("message", "If you can see this, the connection is working properly");
        return ResponseEntity.ok(result);
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    private boolean isPossibleVPNConnection(HttpServletRequest request) {
        String clientIP = getClientIpAddress(request);
        // 檢查是否為常見的 VPN 網段
        return clientIP.startsWith("10.") || 
               clientIP.startsWith("172.") || 
               clientIP.startsWith("192.168.") ||
               clientIP.startsWith("26."); // Radmin VPN 常用網段
    }
}
