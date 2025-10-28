# 🔐 後端認證機制技術文件

## 概述

您的後端使用 **JWT (JSON Web Token)** 認證機制,而 **不使用傳統的 SESSION**。

## 認證方式對比

| 特性 | SESSION (傳統方式) | JWT (本系統) |
|-----|------------------|-------------|
| 儲存位置 | 伺服器記憶體/資料庫 | 客戶端 (localStorage) |
| 狀態 | 有狀態 (Stateful) | 無狀態 (Stateless) |
| 擴展性 | 較差 (需共享 session) | 優秀 (無需共享) |
| 安全性 | 伺服器控制 | Token 簽名驗證 |
| 效能 | 需查詢 session store | 無需額外查詢 |

## 🔄 完整認證流程

### 1. 用戶登入

**API**: `POST /api/auth/login`

**請求**:
```json
{
  "studentId": "admin",
  "password": "admin123",
  "captchaCode": "test",
  "captchaUuid": "test"
}
```

**後端處理** (`AuthService.java`):
```java
public LoginResponse login(LoginRequest request) {
    // 1. 驗證帳號密碼
    User user = userRepository.findByStudentId(request.getStudentId())
        .orElseThrow(() -> new RuntimeException("用戶不存在"));
    
    // 2. 檢查密碼
    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        throw new RuntimeException("密碼錯誤");
    }
    
    // 3. 生成 JWT Token
    String token = jwtTokenUtil.generateToken(
        user.getUsername(),
        user.getRole().name(),
        user.getId(),
        user.getStudentId()
    );
    
    return new LoginResponse(token, userInfo);
}
```

### 2. JWT Token 生成

**檔案**: `JwtTokenUtil.java`

**Token 結構**:
```
eyJhbGciOiJSUzI1NiJ9.eyJyb2xlIjoiU1lTVEVNX0FETUlOIiwidXNlcklkIjoxLCJzdHVkZW50SWQiOiJhZG1pbiIsInN1YiI6Iuezu-e1seeuoeeQhuWToSIsImlhdCI6MTcwOTAxMjM0NSwiZXhwIjoxNzA5MDk4NzQ1fQ.signature
```

**Token 組成**:
- **Header**: `{"alg":"RS256"}` - 使用 RSA256 簽名
- **Payload** (Claims):
  ```json
  {
    "role": "SYSTEM_ADMIN",
    "userId": 1,
    "studentId": "admin",
    "sub": "系統管理員",
    "iat": 1709012345,
    "exp": 1709098745
  }
  ```
- **Signature**: RSA 私鑰簽名

**生成代碼**:
```java
public String generateToken(String username, String role, Long userId, String studentId) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("role", role);           // 角色
    claims.put("userId", userId);       // 用戶ID
    claims.put("studentId", studentId); // 學號
    
    return Jwts.builder()
            .setClaims(claims)
            .setSubject(username)              // 使用者名稱
            .setIssuedAt(Date.from(now))       // 發行時間
            .setExpiration(Date.from(expiration)) // 過期時間 (24小時)
            .signWith(getPrivateKey())         // RSA 私鑰簽名
            .compact();
}
```

### 3. 前端儲存與使用 Token

**登入後儲存**:
```javascript
// index.html 或 admin-dashboard.html
const response = await fetch('/lhu/api/auth/login', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify(loginData)
});

const result = await response.json();
localStorage.setItem('token', result.data.token);        // 儲存 Token
localStorage.setItem('userInfo', JSON.stringify(result.data.userInfo));
```

**API 請求時攜帶**:
```javascript
const token = localStorage.getItem('token');
const response = await fetch('/lhu/api/users', {
    method: 'GET',
    headers: {
        'Authorization': `Bearer ${token}`  // 必須加上 Bearer 前綴
    }
});
```

### 4. 後端驗證 Token

**攔截器**: `JwtAuthenticationFilter.java`

```java
@Override
protected void doFilterInternal(HttpServletRequest request, 
                               HttpServletResponse response, 
                               FilterChain filterChain) {
    
    // 1. 從 Header 取得 Token
    final String requestTokenHeader = request.getHeader("Authorization");
    
    String jwtToken = null;
    String username = null;
    
    // 2. 解析 Token (格式: "Bearer eyJhbGc...")
    if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
        jwtToken = requestTokenHeader.substring(7); // 移除 "Bearer " 前綴
        username = jwtTokenUtil.getUsernameFromToken(jwtToken);
    }
    
    // 3. 驗證 Token 有效性
    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        if (jwtTokenUtil.validateToken(jwtToken, userDetails)) {
            // 4. 設置 Spring Security 認證上下文
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }
    
    filterChain.doFilter(request, response);
}
```

**驗證邏輯**:
```java
public Boolean validateToken(String token, UserDetails userDetails) {
    final String username = getUsernameFromToken(token);
    return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
}

public Boolean isTokenExpired(String token) {
    final Date expiration = getExpirationDateFromToken(token);
    return expiration.before(new Date());
}
```

### 5. Controller 中取得 user_id

**方法一: 從 Token 直接解析** (推薦)

```java
@GetMapping("/my-polls")
public ResponseEntity<?> getMyPolls(HttpServletRequest request) {
    // 1. 從 request 取得 Token
    String token = resolveToken(request);
    
    // 2. 從 Token 解析 userId
    Long userId = jwtTokenUtil.getUserIdFromToken(token);
    
    // 3. 使用 userId 查詢資料
    List<Poll> myPolls = pollService.findByCreatorId(userId);
    
    return ResponseEntity.ok(myPolls);
}

private String resolveToken(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");
    if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
        return bearerToken.substring(7);
    }
    return null;
}
```

**方法二: 從 SecurityContext 取得**

```java
@GetMapping("/my-profile")
public ResponseEntity<?> getMyProfile() {
    // 從 Spring Security 上下文取得當前用戶
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    
    // 根據 username 查詢用戶
    User user = userService.getUserByUsername(username);
    
    return ResponseEntity.ok(user);
}
```

## 🔑 關鍵類別說明

### 1. JwtTokenUtil.java

**功能**: JWT Token 生成與解析工具

**主要方法**:
```java
// 生成 Token
String generateToken(String username, String role, Long userId, String studentId)

// 解析 Token
String getUsernameFromToken(String token)
Long getUserIdFromToken(String token)
String getRoleFromToken(String token)
String getStudentIdFromToken(String token)

// 驗證 Token
Boolean validateToken(String token, UserDetails userDetails)
Boolean isTokenExpired(String token)
```

### 2. JwtAuthenticationFilter.java

**功能**: 攔截所有 HTTP 請求,驗證 JWT Token

**執行時機**: 每個 API 請求之前

**主要流程**:
1. 從 `Authorization` Header 提取 Token
2. 解析 Token 取得 username
3. 驗證 Token 有效性
4. 設置 Spring Security 認證上下文

### 3. SecurityConfig.java

**關鍵配置**:
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        
        // ⭐ 關鍵: 設置為 STATELESS (不使用 SESSION)
        .sessionManagement(session -> 
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        
        // 添加 JWT 過濾器
        .addFilterBefore(jwtAuthenticationFilter, 
            UsernamePasswordAuthenticationFilter.class)
        
        .build();
}
```

## 📊 Token 中的資訊

從 JWT Token 可以取得以下資訊:

| 欄位 | 方法 | 說明 |
|-----|------|------|
| username | `getUsernameFromToken(token)` | 使用者名稱 (如: "系統管理員") |
| userId | `getUserIdFromToken(token)` | 用戶ID (Long) |
| role | `getRoleFromToken(token)` | 角色 (如: "SYSTEM_ADMIN") |
| studentId | `getStudentIdFromToken(token)` | 學號 (如: "admin") |
| exp | `getExpirationDateFromToken(token)` | 過期時間 |

## 🔒 安全性考量

### Token 儲存

- ✅ **使用**: `localStorage` (方便,適合單頁應用)
- ⚠️ **注意**: XSS 攻擊風險
- 🛡️ **防護**: 
  - 輸入驗證和輸出編碼
  - Content Security Policy (CSP)
  - HttpOnly Cookie (更安全,但不適合 CORS)

### Token 過期

- **有效期**: 24 小時 (86400 秒)
- **過期處理**: 前端需要檢查 401 錯誤,導向登入頁面

```javascript
fetch('/api/users', {
    headers: {'Authorization': `Bearer ${token}`}
})
.then(response => {
    if (response.status === 401) {
        // Token 過期,導向登入頁面
        localStorage.clear();
        window.location.href = '/lhu/index.html';
    }
    return response.json();
});
```

### Token 撤銷

**問題**: JWT 是無狀態的,無法直接撤銷

**解決方案**:
1. **短有效期** + **Refresh Token** 機制
2. **Token 黑名單** (需額外儲存,失去無狀態優勢)
3. **修改用戶密碼** 時更新 Token 簽名密鑰

## 💡 使用範例

### 範例 1: 建立投票 (需要 userId)

```java
@PostMapping("/polls")
public ResponseEntity<?> createPoll(@RequestBody PollRequest request, 
                                   HttpServletRequest httpRequest) {
    // 從 Token 取得當前用戶ID
    String token = resolveToken(httpRequest);
    Long userId = jwtTokenUtil.getUserIdFromToken(token);
    
    // 建立投票,設置創建者
    Poll poll = new Poll();
    poll.setCreatorId(userId);
    poll.setTitle(request.getTitle());
    // ...
    
    return ResponseEntity.ok(pollService.save(poll));
}
```

### 範例 2: 查詢自己的資料

```java
@GetMapping("/my-repairs")
public ResponseEntity<?> getMyRepairs(HttpServletRequest request) {
    String token = resolveToken(request);
    Long userId = jwtTokenUtil.getUserIdFromToken(token);
    
    // 只查詢自己提交的報修
    List<Repair> myRepairs = repairService.findByUserId(userId);
    
    return ResponseEntity.ok(myRepairs);
}
```

### 範例 3: 權限檢查

```java
@DeleteMapping("/polls/{id}")
public ResponseEntity<?> deletePoll(@PathVariable Long id, 
                                   HttpServletRequest request) {
    String token = resolveToken(request);
    Long userId = jwtTokenUtil.getUserIdFromToken(token);
    String role = jwtTokenUtil.getRoleFromToken(token);
    
    Poll poll = pollService.findById(id);
    
    // 檢查權限: 只有創建者或管理員可以刪除
    if (!poll.getCreatorId().equals(userId) && 
        !role.contains("ADMIN")) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body("無權限刪除此投票");
    }
    
    pollService.delete(id);
    return ResponseEntity.ok("刪除成功");
}
```

## 🎯 總結

### ❌ 不使用 SESSION 的原因

1. **無狀態**: 方便水平擴展 (多台伺服器)
2. **效能**: 不需要在伺服器端查詢 session
3. **跨域**: 更適合前後端分離架構
4. **行動端**: 更適合 APP 使用

### ✅ 使用 JWT 的優勢

1. **自包含**: Token 本身包含所有必要資訊 (userId, role 等)
2. **無狀態**: 伺服器不需要儲存任何 session 資料
3. **擴展性**: 可以輕鬆加入新的 claims
4. **標準化**: 業界標準,工具鏈成熟

### 🔑 關鍵點

- **user_id 儲存在**: JWT Token 的 `userId` claim 中
- **取得方式**: `jwtTokenUtil.getUserIdFromToken(token)`
- **驗證方式**: `JwtAuthenticationFilter` 自動驗證每個請求
- **Session**: ❌ 完全不使用 (STATELESS 模式)

---

**建立日期**: 2025-10-27  
**技術棧**: Spring Boot 3.3.5 + Spring Security + JWT (jjwt 0.12.6)  
**認證方式**: JWT Token (無狀態)
