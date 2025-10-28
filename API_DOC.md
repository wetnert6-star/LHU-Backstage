# 龍華科大後端 API 文件

## 目錄
- [報修系統 API](#報修系統-api)
- [投票系統 API](#投票系統-api)
- [訂書系統 API](#訂書系統-api)
- [API 使用注意事項](#api-使用注意事項)

## 報修系統 API

### 1. 建立報修單
- **路徑**：`POST /api/repairs`
- **用途**：提交新的報修申請
- **需要認證**：是（JWT Token）
- **請求格式**：
```json
{
  "category": "string",    // 報修類別
  "location": "string",    // 報修地點
  "description": "string", // 報修描述
  "contactInfo": "string"  // 聯絡資訊
}
```
- **回傳格式**：
```json
{
  "success": true,
  "message": "報修單建立成功",
  "data": {
    "repairId": "number",
    "status": "string",
    "createdAt": "datetime"
  }
}
```

### 2. 查詢單一報修單
- **路徑**：`GET /api/repairs/{repairId}`
- **用途**：查看特定報修單詳情
- **需要認證**：是
- **回傳格式**：
```json
{
  "success": true,
  "data": {
    "repairId": "number",
    "category": "string",
    "location": "string",
    "description": "string",
    "status": "string",
    "contactInfo": "string",
    "createdAt": "datetime",
    "updatedAt": "datetime"
  }
}
```

### 3. 查看我的報修單
- **路徑**：`GET /api/repairs/my`
- **用途**：查看當前用戶的所有報修單
- **需要認證**：是

### 4. 按狀態查詢報修單
- **路徑**：`GET /api/repairs/status/{status}`
- **用途**：查詢特定狀態的報修單
- **參數**：status (pending/processing/completed/cancelled)

### 5. 更新報修單狀態
- **路徑**：`PUT /api/repairs/{repairId}/status`
- **用途**：更新報修單狀態
- **需要認證**：是
- **請求格式**：
```json
{
  "status": "string",
  "note": "string"
}
```

### 6. 搜尋報修單
- **路徑**：`GET /api/repairs/search`
- **用途**：搜尋報修單
- **參數**：
  - `keyword`: 關鍵字
  - `startDate`: 開始日期
  - `endDate`: 結束日期

## 投票系統 API

### 1. 建立投票
- **路徑**：`POST /api/polls`
- **用途**：創建新投票
- **需要認證**：是
- **請求格式**：
```json
{
  "title": "string",
  "description": "string",
  "options": [
    {
      "optionText": "string",
      "optionDescription": "string"
    }
  ]
}
```

### 2. 取得投票列表
- **路徑**：`GET /api/polls`
- **用途**：獲取所有投票列表
- **需要認證**：是

### 3. 查看投票詳情
- **路徑**：`GET /api/polls/{pollId}`
- **用途**：獲取特定投票的詳細資訊

### 4. 進行投票
- **路徑**：`POST /api/polls/vote`
- **用途**：提交投票
- **需要認證**：是
- **請求格式**：
```json
{
  "pollId": "number",
  "optionId": "number"
}
```

### 5. 查看投票結果
- **路徑**：`GET /api/polls/{pollId}/results`
- **用途**：查看特定投票的結果統計

### 6. 取得活躍投票
- **路徑**：`GET /api/polls/active`
- **用途**：獲取目前正在進行的投票

### 7. 查看我的投票紀錄
- **路徑**：`GET /api/polls/my-votes`
- **用途**：查看當前用戶的投票歷史
- **需要認證**：是

## API 使用注意事項

### 1. 認證方式
- **標頭格式**：`Authorization: Bearer <your_jwt_token>`
- 所有需要認證的 API 都需要在 Header 中加入 JWT Token

### 2. 錯誤處理
- 所有 API 回傳都會包含 success 欄位
- 如果發生錯誤，會包含 error 訊息

### 3. 分頁處理
- 列表類 API 支援分頁
- 可用參數：
  - `page`: 頁碼（從 0 開始）
  - `size`: 每頁筆數
  - `sort`: 排序欄位

### 4. CORS 設定
已支援以下來源：
- http://localhost:3000
- http://127.0.0.1:3000
- http://localhost:8087
- http://127.0.0.1:8087

---

## 訂書系統 API

### 1. 建立新訂單
- **路徑**：`POST /api/orders`
- **用途**：建立新的圖書訂單
- **需要認證**：是（JWT Token）
- **請求格式**：
```json
{
  "items": [
    {
      "bookId": "number",
      "quantity": "number"
    }
  ],
  "note": "string"
}
```
- **回傳格式**：
```json
{
  "success": true,
  "message": "訂單建立成功",
  "data": {
    "orderId": "number",
    "status": "string",
    "totalAmount": "number",
    "createdAt": "datetime"
  }
}
```

### 2. 查詢訂單列表
- **路徑**：`GET /api/orders`
- **用途**：查詢當前使用者的所有訂單
- **需要認證**：是
- **查詢參數**：
  - `status`: 訂單狀態 (可選)

### 3. 查詢訂單詳情
- **路徑**：`GET /api/orders/{orderId}`
- **用途**：查看特定訂單的詳細資訊
- **需要認證**：是

### 4. 更新訂單狀態
- **路徑**：`PUT /api/orders/{orderId}/status`
- **用途**：更新訂單狀態
- **需要認證**：是
- **請求格式**：
```json
{
  "status": "string",
  "note": "string"
}
```

### 5. 分頁查詢訂單
- **路徑**：`GET /api/orders/page`
- **用途**：分頁查詢訂單列表
- **查詢參數**：
  - `page`: 頁碼（從 0 開始）
  - `size`: 每頁筆數
  - `sort`: 排序欄位

### 6. 管理員功能

#### 6.1 查看所有訂單
- **路徑**：`GET /api/orders/admin/all`
- **用途**：管理員查看所有使用者的訂單
- **需要認證**：是（需要 ADMIN 角色）

#### 6.2 查看訂單詳情
- **路徑**：`GET /api/orders/admin/detail/{orderId}`
- **用途**：管理員查看特定訂單詳情
- **需要認證**：是（需要 ADMIN 角色）

#### 6.3 更新訂單狀態
- **路徑**：`PUT /api/orders/admin/{orderId}/status`
- **用途**：管理員更新訂單狀態
- **需要認證**：是（需要 ADMIN 角色）
- **請求格式**：
```json
{
  "status": "string",
  "note": "string"
}
```

### 7. 訂單統計
- **路徑**：`GET /api/orders/statistics`
- **用途**：獲取訂單統計資訊
- **需要認證**：是（需要 ADMIN 角色）

注意：在開發時建議先使用 Postman 或類似工具測試 API 呼叫是否正常。如需更詳細的參數說明或回傳格式，請聯繫後端開發團隊。
