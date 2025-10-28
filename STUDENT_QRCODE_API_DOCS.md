# 學生 QR Code API 文件

## 概述
本文件說明學生證 QR Code 相關的 API 端點及使用方式。

## 功能說明
- **QR Code 內容**: 包含學號 (studentId) 和驗證簽章 (signature)
- **QR Code 規格**: 300x300 像素, PNG 格式, 容錯率 M
- **安全機制**: 使用 HMAC-SHA256 加密簽章,防止偽造
- **儲存位置**: uploads/qrcodes/ 目錄

## API 端點

### 1. 生成學生 QR Code

**端點**: `POST /api/students/{id}/qrcode`

**描述**: 為指定學生生成專屬的 QR Code

**請求參數**:
- `id` (路徑參數, Long): 學生的 User ID

**請求範例**:
```http
POST http://localhost:8087/lhu/api/students/1/qrcode
```

**成功回應** (200 OK):
```json
{
  "success": true,
  "message": "QR Code 生成成功",
  "data": {
    "studentId": "STU001",
    "qrcodeUrl": "/api/students/1/qrcode",
    "signature": "abc123def456..."
  }
}
```

**錯誤回應** (500 Internal Server Error):
```json
{
  "success": false,
  "message": "QR Code 生成失敗: 學生不存在"
}
```

---

### 2. 取得學生 QR Code 圖片

**端點**: `GET /api/students/{id}/qrcode`

**描述**: 取得指定學生的 QR Code 圖片 (PNG 格式)

**請求參數**:
- `id` (路徑參數, Long): 學生的 User ID

**請求範例**:
```http
GET http://localhost:8087/lhu/api/students/1/qrcode
```

**成功回應** (200 OK):
- Content-Type: `image/png`
- 回傳 PNG 圖片檔案

**錯誤回應**:
- `404 Not Found`: QR Code 尚未生成
- `500 Internal Server Error`: 檔案讀取失敗

**使用場景**:
- 前端顯示學生證 QR Code
- 印製實體學生證
- 下載學生證圖片

---

### 3. 驗證掃描結果

**端點**: `GET /api/students/verify`

**描述**: 驗證掃描 QR Code 後的學號和簽章

**請求參數**:
- `sid` (查詢參數, String): 學號
- `sig` (查詢參數, String): 簽章

**請求範例**:
```http
GET http://localhost:8087/lhu/api/students/verify?sid=STU001&sig=abc123def456...
```

**成功回應 - 驗證通過** (200 OK):
```json
{
  "success": true,
  "valid": true,
  "message": "驗證成功",
  "data": {
    "studentId": "STU001",
    "username": "王小明",
    "email": "student001@example.com",
    "department": "資訊工程系",
    "grade": "大三"
  }
}
```

**成功回應 - 驗證失敗** (200 OK):
```json
{
  "success": false,
  "valid": false,
  "message": "QR Code 簽章無效"
}
```

**錯誤回應** (500 Internal Server Error):
```json
{
  "success": false,
  "valid": false,
  "message": "驗證失敗: 系統錯誤"
}
```

---

## 使用流程

### 情境 1: 學生註冊後生成 QR Code

1. 學生完成註冊 → 取得 User ID
2. 系統呼叫 `POST /api/students/{id}/qrcode` 生成 QR Code
3. 學生可透過 `GET /api/students/{id}/qrcode` 查看或下載 QR Code

### 情境 2: 掃描 QR Code 驗證身分

1. 使用掃描器讀取 QR Code
2. 解析內容取得 `sid` 和 `sig` 參數
3. 呼叫 `GET /api/students/verify?sid={學號}&sig={簽章}`
4. 根據回應結果判斷身分是否有效

---

## QR Code 內容格式

QR Code 編碼的內容格式為:
```
sid={學號}&sig={簽章}
```

**範例**:
```
sid=STU001&sig=YWJjMTIzZGVmNDU2
```

---

## 安全性說明

1. **簽章機制**: 使用 HMAC-SHA256 加密,密鑰儲存在 `application.properties`
2. **防偽造**: 簽章與學號綁定,無法偽造或修改
3. **伺服器驗證**: 掃描後必須透過伺服器驗證,不可離線驗證
4. **時效性**: 簽章永久有效,除非重新生成

---

## 配置參數

在 `application.properties` 中配置:

```properties
# QR Code Configuration
qrcode.secret.key=LHU-Campus-QRCode-Secret-Key-2025
qrcode.upload.dir=uploads/qrcodes
```

---

## 測試步驟

### 使用 Swagger UI 測試

1. 啟動應用程式後,訪問 Swagger UI:
   ```
   http://localhost:8087/lhu/swagger-ui.html
   ```

2. 找到 **Student QR Code** 標籤

3. 測試 `POST /api/students/{id}/qrcode`:
   - 輸入學生 ID (例如: 1)
   - 點擊 Execute
   - 查看生成的簽章

4. 測試 `GET /api/students/{id}/qrcode`:
   - 輸入相同的學生 ID
   - 點擊 Execute
   - 瀏覽器會顯示 QR Code 圖片

5. 使用手機掃描 QR Code,取得內容後測試 `GET /api/students/verify`:
   - 輸入 `sid` 和 `sig` 參數
   - 點擊 Execute
   - 查看驗證結果

---

## 常見問題

### Q1: QR Code 圖片不存在怎麼辦?
A: 系統會自動重新生成,只要資料庫中有 `qrcodeSignature` 欄位。

### Q2: 如何重新生成 QR Code?
A: 再次呼叫 `POST /api/students/{id}/qrcode` 即可覆蓋舊的 QR Code。

### Q3: QR Code 可以離線驗證嗎?
A: 不可以,必須透過 `/api/students/verify` 端點進行伺服器驗證。

### Q4: 簽章會過期嗎?
A: 目前設計為永久有效,除非重新生成。

---

## 未來擴充方向

1. **時效性簽章**: 加入時間戳記,限制 QR Code 有效期限
2. **一次性 QR Code**: 用於特定場景 (如報到、簽到)
3. **批次生成**: 為多位學生批次生成 QR Code
4. **QR Code 樣式自訂**: 加入校徽、顏色等客製化元素
5. **使用記錄**: 記錄每次掃描驗證的時間和地點

---

**文件版本**: 1.0  
**建立日期**: 2025-10-16  
**更新日期**: 2025-10-16
