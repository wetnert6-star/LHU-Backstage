# LHU Backend API 端點文檔

> 此文檔整理了 lhu-backend 項目中所有可用的 API 端點
> 基礎 URL: `http://localhost:8087/lhu`
> 生成日期: 2025年8月19日

## 目錄
1. [認證相關 API (AuthController)](#認證相關-api)
2. [用戶管理 API (UserController)](#用戶管理-api)
3. [驗證碼 API (CaptchaController)](#驗證碼-api)
4. [報修系統 API (RepairController)](#報修系統-api)
5. [投票系統 API (PollController)](#投票系統-api)
6. [訂單系統 API (OrderController)](#訂單系統-api)
7. [市場商品 API (MarketItemController)](#市場商品-api)
8. [聯絡記錄 API (ItemContactController)](#聯絡記錄-api)
9. [貼文系統 API (PostController)](#貼文系統-api)
10. [文件管理 API (FileController)](#文件管理-api)
11. [頭像管理 API (AvatarController)](#頭像管理-api)
12. [網絡信息 API (NetworkController)](#網絡信息-api)
13. [資料庫信息 API (DatabaseController)](#資料庫信息-api)
14. [系統基礎 API (HelloController)](#系統基礎-api)

---

## 認證相關 API
**基礎路徑**: `/api/auth`

### 驗證碼相關
- `GET /api/auth/captcha` - 生成登入驗證碼

### 認證功能
- `POST /api/auth/login` - 用戶登入
- `POST /api/auth/admin-login` - 管理員登入（無驗證碼）
- `POST /api/auth/logout` - 用戶登出
- `POST /api/auth/register` - 用戶註冊

### Token 驗證
- `GET /api/auth/validate` - 驗證 Token 有效性
- `GET /api/auth/userInfo` - 獲取用戶資訊

### 密碼管理
- `PUT /api/auth/updatePassword` - 更新密碼
- `POST /api/auth/forgotPassword` - 忘記密碼
- `POST /api/auth/resetPassword` - 重置密碼
- `GET /api/auth/validateResetToken` - 驗證重置密碼 Token

---

## 用戶管理 API
**基礎路徑**: `/api/users`

### 基礎 CRUD
- `GET /api/users` - 獲取所有用戶列表
- `GET /api/users/{id}` - 根據 ID 獲取用戶
- `GET /api/users/username/{username}` - 根據用戶名獲取用戶
- `POST /api/users` - 創建新用戶
- `PUT /api/users/{id}` - 更新用戶信息
- `DELETE /api/users/{id}` - 刪除用戶

### 用戶狀態管理
- `PUT /api/users/{id}/toggle-status` - 切換用戶狀態
- `PUT /api/users/{id}/enable` - 啟用用戶
- `PUT /api/users/{id}/disable` - 禁用用戶

### 系統初始化
- `POST /api/users/init-admin` - 初始化管理員帳號
- `GET /api/users/debug-db` - 資料庫除錯信息

---

## 驗證碼 API
**基礎路徑**: `/api/captcha`

- `GET /api/captcha/generate` - 生成驗證碼
- `POST /api/captcha/verify` - 驗證驗證碼

---

## 報修系統 API
**基礎路徑**: `/api/repairs`

### 報修管理
- `POST /api/repairs` - 提交新的報修申請
- `GET /api/repairs/{repairId}` - 獲取特定報修詳情
- `DELETE /api/repairs/{repairId}` - 刪除報修申請

### 報修查詢
- `GET /api/repairs` - 獲取報修列表（分頁）
- `GET /api/repairs/my` - 獲取我的報修申請
- `GET /api/repairs/status/{status}` - 根據狀態查詢報修
- `GET /api/repairs/search` - 搜索報修申請
- `GET /api/repairs/category/{category}` - 根據類別查詢報修
- `GET /api/repairs/today` - 獲取今日報修申請
- `GET /api/repairs/timeRange` - 根據時間範圍查詢報修

### 管理員功能
- `GET /api/repairs/admin/all` - 管理員獲取所有報修（含詳細信息）
- `PUT /api/repairs/admin/{repairId}/status` - 管理員更新報修狀態
- `PUT /api/repairs/{repairId}/status` - 更新報修狀態

---

## 投票系統 API
**基礎路徑**: `/api/polls`

### 投票管理
- `POST /api/polls` - 創建新投票
- `GET /api/polls` - 獲取投票列表
- `GET /api/polls/{pollId}` - 獲取特定投票詳情
- `DELETE /api/polls/{pollId}` - 刪除投票

### 投票功能
- `POST /api/polls/vote` - 投票
- `GET /api/polls/{pollId}/results` - 獲取投票結果

### 投票狀態管理
- `PUT /api/polls/{pollId}/status` - 更新投票狀態
- `GET /api/polls/active` - 獲取活躍投票
- `GET /api/polls/my-votes` - 獲取我的投票記錄

---

## 訂單系統 API
**基礎路徑**: `/api/orders`

### 訂單管理
- `POST /api/orders` - 創建新訂單
- `GET /api/orders` - 獲取用戶訂單列表
- `GET /api/orders/page` - 分頁獲取用戶訂單
- `GET /api/orders/detail/{orderId}` - 獲取訂單詳情
- `PUT /api/orders/{orderId}/status` - 更新訂單狀態

### 管理員功能
- `GET /api/orders/admin/all` - 管理員獲取所有訂單
- `GET /api/orders/admin` - 管理員獲取訂單（複雜查詢）
- `GET /api/orders/admin/all/page` - 管理員分頁獲取所有訂單
- `PUT /api/orders/admin/{orderId}/status` - 管理員更新訂單狀態

### 統計功能
- `GET /api/orders/statistics` - 獲取訂單統計信息

---

## 市場商品 API
**基礎路徑**: `/api/market`

### 商品管理
- `POST /api/market/items` - 創建新商品（支援圖片上傳）
- `PUT /api/market/items` - 更新商品信息（支援圖片上傳）
- `GET /api/market/items/{itemId}` - 獲取特定商品詳情
- `POST /api/market/items/list` - 獲取商品列表（複雜查詢）
- `DELETE /api/market/items/{itemId}` - 刪除商品

### 商品圖片管理
- `PUT /api/market/items/{itemId}/image` - 更新商品圖片
- `GET /api/market/images/{imageName}/base64` - 獲取商品圖片（Base64）
- `POST /api/market/images/upload-base64` - 上傳 Base64 圖片

### 商品查詢與管理
- `GET /api/market` - 獲取市場商品列表
- `GET /api/market/{itemId}` - 獲取商品詳情
- `PUT /api/market/{itemId}/status` - 更新商品狀態
- `DELETE /api/market/{itemId}` - 刪除商品

### 管理員功能
- `POST /api/market/admin/query` - 管理員查詢商品
- `PUT /api/market/admin/status` - 管理員批量更新商品狀態

### 統計功能
- `GET /api/market/statistics` - 獲取市場統計信息

---

## 聯絡記錄 API
**基礎路徑**: `/api/contact`

### 聯絡記錄管理
- `POST /api/contact/records` - 創建聯絡記錄
- `GET /api/contact/records/item/{itemId}` - 獲取商品的聯絡記錄
- `GET /api/contact/records/user/{userId}` - 獲取用戶的聯絡記錄
- `PUT /api/contact/records/{recordId}/status` - 更新聯絡記錄狀態
- `DELETE /api/contact/records/{recordId}` - 刪除聯絡記錄

### 聯絡記錄查詢
- `GET /api/contact/records/exists` - 檢查聯絡記錄是否存在
- `PUT /api/contact/records/batch-status` - 批量更新聯絡記錄狀態

### 統計功能
- `GET /api/contact/statistics/item/{itemId}` - 獲取商品聯絡統計
- `GET /api/contact/statistics/user/{userId}` - 獲取用戶聯絡統計

### 管理員功能
- `GET /api/contact/admin/unnotified` - 獲取未通知的聯絡記錄

---

## 貼文系統 API
**基礎路徑**: `/post`

### 貼文管理
- `POST /post/create` - 創建新貼文
- `POST /post/update` - 更新貼文
- `POST /post/getPosts` - 獲取貼文列表

### 互動功能
- `POST /post/toggleLike` - 切換按讚狀態
- `POST /post/createReply` - 創建回覆
- `POST /post/closeApply` - 關閉申請

---

## 文件管理 API
**基礎路徑**: `/api/files`

### 文件上傳
- `POST /api/files/upload` - 上傳單個文件
- `POST /api/files/upload-multiple` - 上傳多個文件

### 文件管理
- `DELETE /api/files/{fileName}` - 刪除文件
- `GET /api/files/image/{fileName}` - 獲取圖片文件
- `GET /api/files/exists/{fileName}` - 檢查文件是否存在

---

## 頭像管理 API
**基礎路徑**: `/api/avatar`

### 頭像管理
- `POST /api/avatar/upload` - 上傳頭像
- `GET /api/avatar` - 獲取當前用戶頭像
- `GET /api/avatar/{username}` - 獲取指定用戶頭像
- `POST /api/avatar/batch` - 批量獲取用戶頭像
- `DELETE /api/avatar` - 刪除當前用戶頭像

---

## 網絡信息 API
**基礎路徑**: `/api/network`

- `GET /api/network/info` - 獲取網絡信息
- `GET /api/network/test` - 網絡連接測試

---

## 資料庫信息 API
**基礎路徑**: `/api/database`

- `GET /api/database/info` - 獲取資料庫信息
- `GET /api/database/test` - 資料庫連接測試

---

## 系統基礎 API
**基礎路徑**: `/api`

- `GET /api/hello` - 系統問候
- `GET /api/health` - 系統健康檢查

---

## 請求格式說明

### 通用響應格式
```json
{
    "success": true,
    "message": "操作成功",
    "data": {},
    "timestamp": "2025-08-19T10:00:00"
}
```

### 認證要求
大部分 API 需要在請求標頭中包含 JWT Token：
```
Authorization: Bearer <your-jwt-token>
```

### 分頁參數
支援分頁的 API 通常接受以下參數：
- `page`: 頁碼（從 0 開始）
- `size`: 每頁大小
- `sort`: 排序方式

### 錯誤處理
- HTTP 400: 請求參數錯誤
- HTTP 401: 未授權或 Token 無效
- HTTP 403: 權限不足
- HTTP 404: 資源不存在
- HTTP 500: 服務器內部錯誤

---

## 注意事項

1. **所有 API 都支援 CORS 跨域請求**
2. **文件上傳使用 multipart/form-data 格式**
3. **日期時間格式使用 ISO 8601 標準**
4. **圖片文件支援 PNG、JPG、JPEG 格式**
5. **部分功能需要管理員權限**

---

*此文檔自動生成於 2025年8月19日，如有更新請重新生成*
