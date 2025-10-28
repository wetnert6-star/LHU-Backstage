# 🎓 LHU Backend API 文件

> **LHU Backend System API Documentation**  
> 包含留言管理系統、二手市集管理系統 API  
> 版本：1.0.0  
> 服務器：`http://4.216.184.186:8087/lhu`

---

## 📋 目錄

- [🔐 認證說明](#認證說明)
- [🌟 系統基礎 API](#系統基礎-api)
- [👤 認證管理 API](#認證管理-api)
- [👥 使用者管理 API](#使用者管理-api)
- [🛠️ 報修系統管理 API](#報修系統管理-api)
- [🗳️ 投票系統 API](#投票系統-api)
- [💬 留言管理 API](#留言管理-api)
- [📦 訂單管理 API](#訂單管理-api)
- [🛒 二手市集 API](#二手市集-api)
- [📞 聯絡記錄 API](#聯絡記錄-api)
- [👤 頭像管理 API](#頭像管理-api)
- [🔐 驗證碼管理 API](#驗證碼管理-api)
- [📁 檔案管理 API](#檔案管理-api)
- [🌐 網路資訊 API](#網路資訊-api)
- [🗄️ 數據庫管理 API](#數據庫管理-api)

---

## 🔐 認證說明

### JWT Token 認證
- **認證方式**：Bearer Token
- **標頭格式**：`Authorization: Bearer <JWT_TOKEN>`
- **獲取方式**：透過登入 API 獲得
- **權限等級**：
  - 🌐 **PUBLIC**：無需 Token
  - 🟢 **USER**：需要 USER 或 ADMIN 角色
  - 🔐 **ADMIN**：僅需 ADMIN 角色

---

## 🌟 系統基礎 API

### 🌐 系統歡迎訊息
```http
GET /api/hello
```
**用途**：獲取系統版本和歡迎訊息  
**權限**：🌐 PUBLIC  
**參數**：無  
**回應格式**：
```json
{
  "message": "歡迎使用 LHU Backend System",
  "version": "1.0.0",
  "timestamp": "2024-01-01T12:00:00"
}
```

### 🌐 系統健康檢查
```http
GET /api/health
```
**用途**：檢查系統運行狀態  
**權限**：🌐 PUBLIC  
**參數**：無  
**回應格式**：
```json
{
  "status": "UP",
  "timestamp": "2024-01-01T12:00:00"
}
```

---

## 👤 認證管理 API

### 🌐 用戶登入
```http
POST /api/auth/login
```
**用途**：用戶登入系統  
**權限**：🌐 PUBLIC  
**請求參數**：
```json
{
  "username": "D12345",
  "password": "password123",
  "captchaCode": "ABCD",
  "captchaUuid": "uuid-123"
}
```
**回應格式**：
```json
{
  "success": true,
  "message": "登入成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "userInfo": {
      "username": "D12345",
      "studentId": "D12345",
      "realName": "張三",
      "department": "資訊工程系",
      "grade": "大一"
    }
  }
}
```

### 🌐 用戶註冊
```http
POST /api/auth/register
```
**用途**：用戶註冊新帳號  
**權限**：🌐 PUBLIC  
**請求參數**：
```json
{
  "studentId": "D12345",
  "email": "student@example.com",
  "realName": "張三",
  "gender": "MALE",
  "department": "資訊工程系",
  "grade": "大一",
  "password": "password123"
}
```

### 🟢 用戶登出
```http
POST /api/auth/logout
```
**用途**：用戶登出系統  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 驗證 Token
```http
GET /api/auth/validate
```
**用途**：驗證 JWT Token 是否有效  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 獲取用戶資訊
```http
GET /api/auth/userInfo
```
**用途**：獲取當前用戶詳細資訊  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🌐 生成驗證碼
```http
GET /api/auth/captcha
```
**用途**：生成圖形驗證碼用於登入  
**權限**：🌐 PUBLIC  
**回應格式**：
```json
{
  "success": true,
  "data": {
    "uuid": "captcha-uuid-123",
    "image": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...",
    "expiryMinutes": 5
  }
}
```

### 🟢 更新密碼
```http
PUT /api/auth/updatePassword
```
**用途**：更新當前用戶密碼  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**請求參數**：
```json
{
  "currentPassword": "oldPassword123",
  "newPassword": "newPassword123"
}
```

### 🌐 忘記密碼
```http
POST /api/auth/forgotPassword
```
**用途**：發送密碼重設郵件  
**權限**：🌐 PUBLIC  
**請求參數**：
```json
{
  "username": "D12345",
  "email": "student@example.com"
}
```

### 🌐 重設密碼
```http
POST /api/auth/resetPassword
```
**用途**：使用重設 Token 重設密碼  
**權限**：🌐 PUBLIC  
**請求參數**：
```json
{
  "resetToken": "reset-token-123",
  "newPassword": "newPassword123",
  "confirmPassword": "newPassword123"
}
```

---

## 👥 使用者管理 API

### 🔐 獲取使用者列表
```http
GET /api/users?page=0&size=20&role=USER&grade=大一&department=資訊工程系
```
**用途**：管理員專用，獲取分頁使用者列表  
**權限**：🔐 ADMIN  
**查詢參數**：
- `page`: 頁碼 (預設: 0)
- `size`: 每頁數量 (預設: 20)
- `role`: 角色篩選 (USER/ADMIN)
- `grade`: 年級篩選
- `department`: 科系篩選
- `isActive`: 啟用狀態篩選
- `sort`: 排序欄位 (預設: createdAt)
- `direction`: 排序方向 (預設: desc)

### 🔐 根據ID查詢使用者
```http
GET /api/users/{id}
```
**用途**：根據使用者ID獲取詳細資訊  
**權限**：🔐 ADMIN  
**路徑參數**：
- `id`: 使用者ID

### 🔐 根據使用者名稱查詢
```http
GET /api/users/username/{username}
```
**用途**：根據使用者名稱獲取詳細資訊  
**權限**：🔐 ADMIN  
**路徑參數**：
- `username`: 使用者名稱

### 🔐 創建新使用者
```http
POST /api/users
```
**用途**：管理員創建新使用者帳號  
**權限**：🔐 ADMIN  
**請求參數**：
```json
{
  "username": "D12345",
  "email": "student@example.com",
  "studentId": "D12345",
  "realName": "張三",
  "gender": "MALE",
  "department": "資訊工程系",
  "grade": "大一",
  "role": "USER"
}
```

### 🔐 更新使用者資料
```http
PUT /api/users/{id}
```
**用途**：管理員更新使用者詳細資料  
**權限**：🔐 ADMIN

### 🔐 刪除使用者
```http
DELETE /api/users/{id}
```
**用途**：管理員刪除指定使用者  
**權限**：🔐 ADMIN

### 🔐 切換使用者狀態
```http
PUT /api/users/{id}/toggle-status
```
**用途**：管理員切換使用者啟用/停用狀態  
**權限**：🔐 ADMIN

### 🔐 啟用使用者
```http
PUT /api/users/{id}/enable
```
**用途**：管理員啟用使用者帳號  
**權限**：🔐 ADMIN

### 🔐 停用使用者
```http
PUT /api/users/{id}/disable
```
**用途**：管理員停用使用者帳號  
**權限**：🔐 ADMIN

### 🔐 搜尋使用者
```http
GET /api/users/search?keyword=張三&page=0&size=20
```
**用途**：根據關鍵字搜尋使用者  
**權限**：🔐 ADMIN

### 🔐 使用者統計
```http
GET /api/users/statistics
```
**用途**：獲取使用者統計資訊  
**權限**：🔐 ADMIN

### 🌐 初始化管理員帳號
```http
POST /api/users/init-admin
```
**用途**：創建或更新管理員帳號（admin/admin123）  
**權限**：🌐 PUBLIC

---

## 🛠️ 報修系統管理 API

### 🟢 提交報修申請
```http
POST /api/repairs
```
**用途**：建立新的報修單  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**請求參數**：
```json
{
  "category": "電腦設備",
  "location": "資訊中心301室",
  "description": "電腦無法開機，按下電源鍵沒有反應",
  "contactInfo": "張三, 分機1234, email@example.com",
  "images": ["uploads/uuid1.jpg", "uploads/uuid2.png"],
  "timestamp": "2024-01-01T12:00:00"
}
```

### 🟢 查詢報修單列表
```http
GET /api/repairs?page=0&size=20&sortBy=createdAt&sortDir=desc
```
**用途**：查詢報修單，用戶只能看到自己的，管理員可看全部  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 查詢單一報修單
```http
GET /api/repairs/{repairId}
```
**用途**：根據報修單ID查詢詳細資訊  
**權限**：🟢 USER

### 🟢 獲取我的報修記錄
```http
GET /api/repairs/my
```
**用途**：查詢當前用戶提交的所有報修單  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🔐 管理員獲取所有報修單
```http
GET /api/repairs/admin?page=0&size=20
```
**用途**：管理員專用，支援分頁查詢所有報修單  
**權限**：🔐 ADMIN

### 🟢 用戶更新報修狀態
```http
PUT /api/repairs/{repairId}/status?status=CANCELLED
```
**用途**：允許用戶更新報修單狀態  
**權限**：🟢 USER  
**查詢參數**：
- `status`: 新狀態 (CANCELLED)

### 🔐 管理員更新報修狀態
```http
PUT /api/repairs/admin/{repairId}/status?status=IN_PROGRESS
```
**用途**：管理員可更新任意報修單狀態  
**權限**：🔐 ADMIN  
**標頭**：`Authorization: Bearer <token>`  
**查詢參數**：
- `status`: 新狀態 (PENDING, IN_PROGRESS, COMPLETED, CANCELLED)

### 🟢 按狀態查詢報修單
```http
GET /api/repairs/status/{status}
```
**用途**：根據報修狀態篩選查詢  
**權限**：🟢 USER  
**路徑參數**：
- `status`: 報修狀態 (PENDING, IN_PROGRESS, COMPLETED, CANCELLED)

### 🟢 按類別查詢報修單
```http
GET /api/repairs/category/{category}
```
**用途**：根據報修類別篩選查詢  
**權限**：🟢 USER

### 🟢 搜尋報修單
```http
GET /api/repairs/search?keyword=電腦故障
```
**用途**：根據關鍵字搜尋報修單內容  
**權限**：🟢 USER

### 🟢 查詢今日報修單
```http
GET /api/repairs/today
```
**用途**：獲取今天提交的所有報修單  
**權限**：🟢 USER

### 🟢 按時間範圍查詢
```http
GET /api/repairs/time-range?startTime=2024-01-01T00:00:00&endTime=2024-12-31T23:59:59
```
**用途**：根據指定時間範圍查詢報修單  
**權限**：🟢 USER

### 🟢 刪除報修單
```http
DELETE /api/repairs/{repairId}
```
**用途**：根據ID刪除指定的報修單  
**權限**：🟢 USER

### 🔐 獲取統計資料
```http
GET /api/repairs/statistics
```
**用途**：管理員專用，獲取報修系統統計資料  
**權限**：🔐 ADMIN

---

## 🗳️ 投票系統 API

### 🌐 獲取投票列表
```http
GET /api/polls?status=ACTIVE&type=STUDENT_PRESIDENT&page=0&size=10
```
**用途**：獲取投票列表，支援分頁和篩選  
**權限**：🌐 PUBLIC  
**查詢參數**：
- `status`: 投票狀態 (DRAFT, ACTIVE, PAUSED, ENDED, CANCELLED)
- `type`: 投票類型 (STUDENT_PRESIDENT, FOOD_RATING, ACTIVITY_SURVEY, GENERAL, SINGLE_CHOICE, MULTIPLE_CHOICE)
- `page`: 頁碼 (預設: 0)
- `size`: 每頁大小 (預設: 10)

### 🟢 創建投票
```http
POST /api/polls
```
**用途**：創建新的投票活動  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**請求參數**：
```json
{
  "title": "學生會長選舉",
  "description": "選出新一屆學生會長",
  "type": "STUDENT_PRESIDENT",
  "startDate": "2024-01-01T00:00:00",
  "endDate": "2024-01-31T23:59:59",
  "maxParticipants": 1250,
  "allowMultipleVotes": false,
  "requireLogin": true,
  "options": [
    {
      "optionText": "候選人A - 張小明",
      "optionDescription": "資訊系三年級，學生會幹部經驗豐富",
      "displayOrder": 1,
      "imageUrl": "https://example.com/image.jpg"
    }
  ]
}
```

### 🌐 獲取投票詳情
```http
GET /api/polls/{pollId}
```
**用途**：根據ID獲取投票詳細資訊  
**權限**：🌐 PUBLIC

### 🌐 進行投票
```http
POST /api/polls/vote
```
**用途**：對指定投票進行投票  
**權限**：🌐 PUBLIC  
**請求參數**：
```json
{
  "pollId": 1,
  "optionId": 3,
  "isAnonymous": false
}
```

### 🌐 獲取投票結果
```http
GET /api/polls/{pollId}/results
```
**用途**：獲取投票的統計結果  
**權限**：🌐 PUBLIC

### 🌐 獲取進行中的投票
```http
GET /api/polls/active
```
**用途**：獲取所有進行中的投票  
**權限**：🌐 PUBLIC

### 🟢 獲取我的投票記錄
```http
GET /api/polls/my-votes
```
**用途**：獲取當前用戶的投票記錄  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🔐 更新投票狀態
```http
PUT /api/polls/{pollId}/status?status=ACTIVE
```
**用途**：更新投票的狀態（僅管理員）  
**權限**：🔐 ADMIN  
**標頭**：`Authorization: Bearer <token>`

### 🔐 刪除投票
```http
DELETE /api/polls/{pollId}
```
**用途**：刪除指定的投票（僅管理員）  
**權限**：🔐 ADMIN  
**標頭**：`Authorization: Bearer <token>`

### 🔐 獲取投票統計
```http
GET /api/polls/statistics
```
**用途**：獲取投票系統統計資料（管理員專用）  
**權限**：🔐 ADMIN  
**標頭**：`Authorization: Bearer <token>`

---

## 💬 留言管理 API

### 🟢 創建新留言
```http
POST /api/posts
```
**用途**：用戶發表新留言  
**權限**：🟢 USER  
**請求參數**：
```json
{
  "userId": 1,
  "userName": "張三",
  "postContent": "這是一則新留言",
  "postStatus": 1
}
```

### 🟢 更新留言
```http
POST /api/posts/update
```
**用途**：更新已發表的留言內容或狀態  
**權限**：🟢 USER

### 🟢 取得留言清單
```http
POST /api/posts/getPosts
```
**用途**：支援分頁、排序、搜尋的留言查詢  
**權限**：🟢 USER  
**標頭**：`User-Id: {userId}` (可選)  
**請求參數**：
```json
{
  "keyword": "搜尋關鍵字",
  "sortBy": "createdAt",
  "sortOrder": "desc",
  "page": 0,
  "size": 10,
  "daysLimit": 30,
  "postStatus": 1
}
```

### 🟢 切換按讚狀態
```http
POST /api/posts/toggleLike
```
**用途**：對留言進行按讚或取消按讚  
**權限**：🟢 USER  
**請求參數**：
```json
{
  "postId": 1,
  "userId": 1
}
```

### 🟢 新增回覆
```http
POST /api/posts/createReply
```
**用途**：對留言進行回覆  
**權限**：🟢 USER  
**請求參數**：
```json
{
  "postId": 1,
  "userId": 1,
  "userName": "張三",
  "content": "這是回覆內容"
}
```

### 🟢 關閉留言回覆功能
```http
POST /api/posts/closeApply
```
**用途**：關閉指定留言的回覆功能  
**權限**：🟢 USER  
**請求參數**：
```json
{
  "postId": 1,
  "userId": 1
}
```

---

## 📦 訂單管理 API

### 🟢 建立新訂單
```http
POST /api/orders
```
**用途**：建立新的圖書訂單  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**請求參數**：
```json
{
  "pickupMethod": "宅配取貨",
  "items": [
    {
      "bookTitle": "計算機概論",
      "isbn": "BO20250115001",
      "publisher": "某出版社",
      "quantity": 1,
      "price": 450.0
    }
  ]
}
```

### 🟢 查詢訂單列表
```http
GET /api/orders?status=PROCESSING
```
**用途**：查詢當前使用者的所有訂單  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**查詢參數**：
- `status`: 訂單狀態過濾

### 🟢 查詢訂單列表（分頁）
```http
GET /api/orders/page?page=0&size=10
```
**用途**：分頁查詢當前使用者的訂單  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 查詢訂單詳情
```http
GET /api/orders/detail/{orderId}
```
**用途**：根據訂單ID查詢詳細資訊  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 更新訂單狀態
```http
PUT /api/orders/{orderId}/status?status=COMPLETED
```
**用途**：更新指定訂單的狀態  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 查詢訂單統計
```http
GET /api/orders/statistics
```
**用途**：查詢當前使用者的訂單統計資訊  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**回應格式**：
```json
{
  "success": true,
  "data": {
    "totalOrders": 10,
    "processingOrders": 3,
    "completedOrders": 6,
    "cancelledOrders": 1
  }
}
```

### 🔐 管理員查詢所有訂單
```http
GET /api/orders/admin/all?status=PROCESSING
```
**用途**：管理員專用：查詢系統中所有的訂單  
**權限**：🔐 ADMIN

### 🔐 管理員查詢訂單（分頁）
```http
GET /api/orders/admin?page=0&size=20&status=PROCESSING
```
**用途**：管理員專用：分頁查詢系統中所有的訂單  
**權限**：🔐 ADMIN

### 🔐 管理員更新訂單狀態
```http
PUT /api/orders/admin/{orderId}/status?status=COMPLETED
```
**用途**：管理員專用：更新任意訂單的狀態  
**權限**：🔐 ADMIN

---

## 🛒 二手市集 API

### 🟢 創建商品
```http
POST /api/market-items
```
**用途**：創建新的二手市集商品  
**權限**：🟢 USER  
**請求類型**：`multipart/form-data`  
**參數**：
- `marketItem`: JSON 格式商品資訊
- `file`: 商品圖片檔案 (可選)

**商品資訊格式**：
```json
{
  "userAccount": "D12345",
  "itemName": "二手筆電",
  "itemType": "3C產品",
  "itemCategory": "電腦",
  "itemPrice": 15000.0,
  "itemInfo": "九成新筆電，功能正常"
}
```

### 🟢 更新商品
```http
PUT /api/market-items
```
**用途**：更新現有商品資訊  
**權限**：🟢 USER  
**請求類型**：`multipart/form-data`

### 🟢 更新商品圖片
```http
PUT /api/market-items/{itemId}/image
```
**用途**：單獨更新商品圖片  
**權限**：🟢 USER  
**請求類型**：`multipart/form-data`

### 🟢 獲取商品列表
```http
GET /api/market-items?page=0&size=10&status=上架中&category=3C產品
```
**用途**：分頁獲取商品列表  
**權限**：🟢 USER  
**查詢參數**：
- `page`: 頁碼 (預設: 0)
- `size`: 每頁大小 (預設: 10)
- `status`: 狀態篩選
- `category`: 類別篩選

### 🟢 獲取單個商品
```http
GET /api/market-items/{itemId}
```
**用途**：根據ID獲取商品詳情  
**權限**：🟢 USER

### 🟢 更新商品狀態
```http
PUT /api/market-items/{itemId}/status
```
**用途**：更新商品狀態  
**權限**：🟢 USER  
**請求參數**：
```json
{
  "status": "已售出"
}
```

### 🟢 刪除商品
```http
DELETE /api/market-items/{itemId}
```
**用途**：刪除指定商品  
**權限**：🟢 USER

### 🟢 獲取商品統計
```http
GET /api/market-items/statistics
```
**用途**：獲取商品相關統計數據  
**權限**：🟢 USER

### 🟢 根據條件查詢商品
```http
POST /api/market-items/items/list
```
**用途**：根據條件查詢商品列表  
**權限**：🟢 USER

### 🟢 Base64圖片轉換
```http
GET /api/market-items/images/{imageName}/base64
```
**用途**：將圖片轉換為Base64格式  
**權限**：🟢 USER

### 🟢 Base64保存為圖片
```http
POST /api/market-items/images/upload-base64?base64Data=...&fileName=image.jpg
```
**用途**：將Base64數據保存為圖片檔案  
**權限**：🟢 USER

### 🔐 後台查詢商品
```http
POST /api/market-items/admin/query
```
**用途**：後台管理系統查詢商品  
**權限**：🔐 ADMIN

### 🔐 後台更新商品狀態
```http
PUT /api/market-items/admin/status
```
**用途**：後台管理更新商品狀態  
**權限**：🔐 ADMIN

---

## 📞 聯絡記錄 API

### 🟢 創建聯絡記錄
```http
POST /api/contact/records
```
**用途**：創建商品聯絡記錄  
**權限**：🟢 USER  
**請求參數**：
```json
{
  "itemId": 1,
  "userAccount": "D12345",
  "contactMessage": "請問這個商品還有嗎？"
}
```

### 🟢 獲取商品聯絡記錄
```http
GET /api/contact/records/item/{itemId}
```
**用途**：根據商品ID獲取聯絡記錄列表  
**權限**：🟢 USER

### 🟢 獲取用戶聯絡記錄
```http
GET /api/contact/records/user/{userId}
```
**用途**：根據用戶ID獲取聯絡記錄列表  
**權限**：🟢 USER

### 🟢 更新聯絡記錄狀態
```http
PUT /api/contact/records/{recordId}/status?status=1
```
**用途**：更新聯絡記錄的狀態  
**權限**：🟢 USER

### 🟢 批量更新聯絡記錄狀態
```http
PUT /api/contact/records/batch-status?recordIds=1,2,3&status=1
```
**用途**：批量更新多個聯絡記錄的狀態  
**權限**：🟢 USER

### 🟢 檢查聯絡記錄是否存在
```http
GET /api/contact/records/exists?itemId=1&userId=1
```
**用途**：檢查指定商品和用戶是否已有聯絡記錄  
**權限**：🟢 USER

### 🟢 刪除聯絡記錄
```http
DELETE /api/contact/records/{recordId}
```
**用途**：刪除指定的聯絡記錄  
**權限**：🟢 USER

### 🟢 統計商品聯絡數
```http
GET /api/contact/statistics/item/{itemId}
```
**用途**：統計指定商品的聯絡人數  
**權限**：🟢 USER

### 🟢 統計用戶聯絡數
```http
GET /api/contact/statistics/user/{userId}
```
**用途**：統計指定用戶的聯絡次數  
**權限**：🟢 USER

### 🔐 獲取未通知記錄
```http
GET /api/contact/admin/unnotified
```
**用途**：獲取所有未發送通知的聯絡記錄  
**權限**：🔐 ADMIN

---

## 👤 頭像管理 API

### 🟢 上傳頭像
```http
POST /api/avatar/upload
```
**用途**：上傳並更新使用者頭像圖片  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**請求類型**：`multipart/form-data`  
**參數**：
- `file`: 頭像圖片檔案

### 🟢 獲取當前使用者頭像
```http
GET /api/avatar
```
**用途**：根據JWT token獲取當前使用者的頭像  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 根據使用者名稱獲取頭像
```http
GET /api/avatar/{username}
```
**用途**：根據使用者名稱獲取指定使用者的頭像  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 批量獲取使用者頭像
```http
POST /api/avatar/batch
```
**用途**：根據使用者ID列表批量獲取頭像  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`  
**請求參數**：
```json
[1, 2, 3, 4, 5]
```

### 🟢 刪除使用者頭像
```http
DELETE /api/avatar
```
**用途**：刪除當前使用者的頭像  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

---

## 🔐 驗證碼管理 API

### 🌐 生成驗證碼
```http
GET /api/captcha/generate
```
**用途**：生成圖形驗證碼，用於使用者認證  
**權限**：🌐 PUBLIC  
**回應格式**：
```json
{
  "success": true,
  "data": {
    "uuid": "captcha-uuid-123",
    "image": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...",
    "expiryMinutes": 5
  }
}
```

### 🌐 驗證驗證碼
```http
POST /api/captcha/verify?uuid=captcha-uuid-123&code=ABCD
```
**用途**：驗證使用者輸入的驗證碼是否正確  
**權限**：🌐 PUBLIC  
**查詢參數**：
- `uuid`: 驗證碼唯一識別碼
- `code`: 使用者輸入的驗證碼

---

## 📁 檔案管理 API

### 🌐 上傳檔案
```http
POST /api/files/upload
```
**用途**：上傳單個檔案  
**權限**：🌐 PUBLIC  
**請求類型**：`multipart/form-data`

### 🌐 批量上傳檔案
```http
POST /api/files/upload-multiple
```
**用途**：批量上傳多個檔案  
**權限**：🌐 PUBLIC  
**請求類型**：`multipart/form-data`

### 🌐 獲取圖片Base64
```http
GET /api/files/image/{fileName}
```
**用途**：獲取指定圖片的Base64格式  
**權限**：🌐 PUBLIC

### 🌐 檢查檔案是否存在
```http
GET /api/files/exists/{fileName}
```
**用途**：檢查指定檔案是否存在  
**權限**：🌐 PUBLIC

### 🌐 刪除檔案
```http
DELETE /api/files/{fileName}
```
**用途**：刪除指定檔案  
**權限**：🌐 PUBLIC

---

## 🌐 網路資訊 API

### 🟢 獲取網路資訊
```http
GET /api/network/info
```
**用途**：獲取服務器和客戶端的詳細網路資訊  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 測試網路連接
```http
GET /api/network/test
```
**用途**：測試後端服務是否正常運行  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

---

## 🗄️ 數據庫管理 API

### 🟢 獲取數據庫資訊
```http
GET /api/database/info
```
**用途**：獲取數據庫的基本資訊，包括產品名稱、版本等  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

### 🟢 測試數據庫連接
```http
GET /api/database/test
```
**用途**：測試數據庫連接是否正常  
**權限**：🟢 USER  
**標頭**：`Authorization: Bearer <token>`

---

## 📝 通用回應格式

### 成功回應
```json
{
  "success": true,
  "message": "操作成功",
  "data": { /* 實際數據 */ },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 錯誤回應
```json
{
  "success": false,
  "message": "錯誤訊息",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

### 分頁回應格式
```json
{
  "success": true,
  "data": {
    "totalElements": 100,
    "totalPages": 10,
    "numberOfElements": 10,
    "size": 10,
    "number": 0,
    "content": [ /* 實際數據陣列 */ ],
    "first": true,
    "last": false,
    "empty": false
  }
}
```

---

## 🔧 狀態碼說明

| 狀態碼 | 說明 |
|--------|------|
| 200 | 操作成功 |
| 201 | 創建成功 |
| 400 | 請求參數錯誤 |
| 401 | 未授權/Token無效 |
| 403 | 權限不足 |
| 404 | 資源不存在 |
| 500 | 系統內部錯誤 |

---

## 📞 技術支援

如有任何API使用問題，請聯繫開發團隊。

**最後更新時間**：2024年1月1日
