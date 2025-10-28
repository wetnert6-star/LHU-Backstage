# 票券系統資料表與 API 規格文件

**版本:** 1.0  
**更新日期:** 2025-10-22  
**專案:** LHU Backend  

---

## 目錄

1. [資料表結構](#1-資料表結構)
2. [API 端點與 POST 欄位](#2-api-端點與-post-欄位)
3. [校驗規則與注意事項](#3-校驗規則與注意事項)
4. [範例請求](#4-範例請求)

---

## 1. 資料表結構

票券系統由四張核心資料表組成,已透過 Flyway 遷移檔 `V3__Ticket_Tables.sql` 自動建立:

### 1.1 `ticket_item` (票券品項)

| 欄位名稱       | 型別           | 說明                                    | 約束                    |
|---------------|----------------|-----------------------------------------|------------------------|
| `itemId`      | `BIGINT`       | 主鍵,品項 ID                            | `PK`, `IDENTITY(1,1)`  |
| `name`        | `NVARCHAR(200)`| 票券名稱                                | `NOT NULL`             |
| `amount`      | `INT`          | 票券面額 (整數金額)                      | `NOT NULL`             |
| `restrictStore` | `BIT`        | 是否限定特定店家兌換                     | `NOT NULL`, `DEFAULT 0`|
| `storeUserId` | `BIGINT`       | 限定店家的使用者 ID                      | `NULL`, `FK → users.id`|
| `expiryDate`  | `DATETIME2(0)` | 票券到期日期                            | `NULL`                 |

**索引與約束:**
- 主鍵: `PK_ticket_item (itemId)`
- 外鍵: `FK_ticket_item_storeUser (storeUserId → users.id)`

---

### 1.2 `ticket_issue` (發行批次)

| 欄位名稱          | 型別           | 說明                                    | 約束                        |
|------------------|----------------|-----------------------------------------|----------------------------|
| `issueId`        | `BIGINT`       | 主鍵,發行批次 ID                        | `PK`, `IDENTITY(1,1)`      |
| `itemId`         | `BIGINT`       | 關聯的票券品項 ID                       | `NOT NULL`, `FK → ticket_item.itemId` |
| `redeemableCount`| `INT`          | 可兌換數量                              | `NOT NULL`, `DEFAULT 0`    |
| `redeemedCount`  | `INT`          | 已兌換數量                              | `NOT NULL`, `DEFAULT 0`    |
| `createdAt`      | `DATETIME2(0)` | 建立時間                                | `NOT NULL`, `DEFAULT SYSUTCDATETIME()` |
| `updatedAt`      | `DATETIME2(0)` | 更新時間                                | `NOT NULL`, `DEFAULT SYSUTCDATETIME()` |

**索引與約束:**
- 主鍵: `PK_ticket_issue (issueId)`
- 外鍵: `FK_ticket_issue_item (itemId → ticket_item.itemId)`
- 索引: `IX_ticket_issue_itemId (itemId)`

---

### 1.3 `ticket_serial` (單張序號)

| 欄位名稱        | 型別           | 說明                                    | 約束                        |
|----------------|----------------|-----------------------------------------|----------------------------|
| `serialId`     | `BIGINT`       | 主鍵,序號 ID                            | `PK`, `IDENTITY(1,1)`      |
| `issueId`      | `BIGINT`       | 關聯的發行批次 ID                       | `NOT NULL`, `FK → ticket_issue.issueId` |
| `serialNumber` | `VARCHAR(64)`  | 唯一序號字串                            | `NOT NULL`, `UNIQUE`       |
| `status`       | `VARCHAR(20)`  | 序號狀態                                | `NOT NULL`, `DEFAULT 'REDEEMABLE'`, `CHECK (REDEEMABLE/REDEEMED/EXPIRED)` |
| `redeemedAt`   | `DATETIME2(0)` | 兌換時間                                | `NULL`                     |
| `redeemedBy`   | `BIGINT`       | 兌換操作者使用者 ID                      | `NULL`, `FK → users.id`    |

**索引與約束:**
- 主鍵: `PK_ticket_serial (serialId)`
- 外鍵: 
  - `FK_ticket_serial_issue (issueId → ticket_issue.issueId)`
  - `FK_ticket_serial_redeemedBy_user (redeemedBy → users.id)`
- 唯一索引: `UQ_ticket_serial_serialNumber (serialNumber)`
- 索引: `IX_ticket_serial_issueId (issueId)`
- 檢查約束: `CK_ticket_serial_status` (限定 `REDEEMABLE`, `REDEEMED`, `EXPIRED`)

---

### 1.4 `ticket_recipient` (持有人指派)

| 欄位名稱      | 型別            | 說明                                    | 約束                        |
|--------------|----------------|-----------------------------------------|----------------------------|
| `recipientId`| `BIGINT`       | 主鍵,受領人 ID                          | `PK`, `IDENTITY(1,1)`      |
| `serialId`   | `BIGINT`       | 關聯的序號 ID                           | `NOT NULL`, `FK → ticket_serial.serialId`, `UNIQUE` |
| `ownerUserId`| `BIGINT`       | 持有人使用者 ID (學生領取後填入)         | `NULL`, `FK → users.id`    |
| `ownerName`  | `NVARCHAR(100)`| 持有人姓名 (學生領取後填入)              | `NULL`                     |

**索引與約束:**
- 主鍵: `PK_ticket_recipient (recipientId)`
- 外鍵:
  - `FK_ticket_recipient_serial (serialId → ticket_serial.serialId)`
  - `FK_ticket_recipient_ownerUser (ownerUserId → users.id)`
- 唯一索引: `UX_ticket_recipient_serialId (serialId)` _(每個序號只能有一筆 recipient 記錄)_
- 索引: `IX_ticket_recipient_ownerUserId (ownerUserId)` _(快速查詢「我的票券」)_

---

### 1.5 資料流程說明

1. **建立品項** → 在 `ticket_item` 新增一筆票券定義
2. **發行批次** → 在 `ticket_issue` 建立發行記錄,並在 `ticket_serial` 生成多筆序號
3. **初始化受領人** → 為每個序號在 `ticket_recipient` 建立一筆記錄 (初始 `ownerUserId` 與 `ownerName` 為 `NULL`)
4. **學生領取** → 將 `ticket_recipient.ownerUserId` 與 `ownerName` 更新為學生資訊
5. **兌換** → 更新 `ticket_serial.status` 為 `REDEEMED`,填入 `redeemedAt` 與 `redeemedBy`,並遞增 `ticket_issue.redeemedCount`

---

## 2. API 端點與 POST 欄位

所有票券 API 端點基礎路徑為 `/api/ticket`。

### 2.1 建立票券品項

**端點:** `POST /api/ticket/items`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 建立新的票券品項定義

#### 請求參數 (TicketItemRequest)

| 欄位名稱         | 型別      | 必填 | 說明                                               |
|-----------------|-----------|------|----------------------------------------------------|
| `name`          | `String`  | ✅   | 票券名稱 (不可空白)                                 |
| `amount`        | `Integer` | ✅   | 票券面額 (整數金額)                                 |
| `restrictStore` | `Boolean` | ❌   | 是否限定特定店家兌換 (預設 `false`)                  |
| `storeUserId`   | `Long`    | ❌   | 限定店家的使用者 ID (`restrictStore` 為 `true` 時建議提供) |
| `expiryDate`    | `String`  | ❌   | 票券到期日期,格式: `yyyy-MM-dd` 或 `yyyy-MM-dd HH:mm:ss` |

#### 回應範例

```json
{
  "success": true,
  "message": "建立成功",
  "data": {
    "itemId": 1,
    "name": "50元抵用券",
    "amount": 50,
    "restrictStore": false,
    "storeUserId": null,
    "expiryDate": "2025-12-31T00:00:00"
  }
}
```

---

### 2.2 查詢票券品項列表

**端點:** `GET /api/ticket/items`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 取得所有票券品項列表

#### 回應範例

```json
{
  "success": true,
  "message": null,
  "data": [
    {
      "itemId": 1,
      "name": "50元抵用券",
      "amount": 50,
      "restrictStore": false,
      "storeUserId": null,
      "expiryDate": "2025-12-31T00:00:00"
    }
  ]
}
```

---

### 2.3 查詢票券品項詳情

**端點:** `GET /api/ticket/items/{itemId}/details`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 查詢指定票券品項的詳細資訊,包含發行批次統計

#### 路徑參數

| 參數名稱  | 型別   | 說明      |
|----------|--------|-----------|
| `itemId` | `Long` | 票券品項 ID |

#### 回應範例 (TicketItemDetailsResponse)

```json
{
  "success": true,
  "message": null,
  "data": {
    "item": {
      "itemId": 1,
      "name": "50元抵用券",
      "amount": 50,
      "restrictStore": false,
      "storeUserId": null,
      "expiryDate": "2025-12-31T00:00:00"
    },
    "issueBriefs": [
      {
        "issueId": 101,
        "redeemableCount": 100,
        "redeemedCount": 25,
        "createdAt": "2025-10-15T10:30:00",
        "updatedAt": "2025-10-22T14:20:00"
      }
    ]
  }
}
```

---

### 2.4 發行票券批次

**端點:** `POST /api/ticket/issue`  
**權限:** `ADMIN` (僅管理員可發行)  
**說明:** 為指定品項建立發行批次,並自動生成序號與預設受領人記錄

#### 請求參數 (IssueTicketsRequest)

| 欄位名稱    | 型別      | 必填 | 說明                          |
|------------|-----------|------|-------------------------------|
| `itemId`   | `Long`    | ✅   | 目標票券品項 ID                |
| `quantity` | `Integer` | ✅   | 發行數量 (必須 > 0)            |
| `notes`    | `String`  | ❌   | 備註說明                       |

#### 回應範例 (IssueTicketsResponse)

```json
{
  "success": true,
  "message": "發行成功",
  "data": {
    "issueId": 101,
    "itemId": 1,
    "requestedQuantity": 100,
    "createdQuantity": 100,
    "recipientIds": [1001, 1002, 1003, "... (共100筆)"],
    "serialNumbersPreview": [
      "TKT-20251022-ABC123",
      "TKT-20251022-DEF456",
      "TKT-20251022-GHI789"
    ]
  }
}
```

---

### 2.5 學生領取票券

**端點:** `POST /api/ticket/claimOne`  
**權限:** `USER` 或 `ADMIN`  
**說明:** 學生領取一張尚未被指派的票券 (將 `ticket_recipient` 的 `ownerUserId` 與 `ownerName` 綁定為當前使用者)

#### 請求標頭

```
Authorization: Bearer <JWT_TOKEN>
```

#### 請求參數 (ClaimTicketRequest)

| 欄位名稱  | 型別   | 必填 | 說明           |
|----------|--------|------|----------------|
| `itemId` | `Long` | ✅   | 目標票券品項 ID |

#### 回應範例 (ClaimTicketResponse)

```json
{
  "success": true,
  "message": "領取成功",
  "data": {
    "recipientId": 1001,
    "serialId": 5001,
    "serialNumber": "TKT-20251022-ABC123"
  }
}
```

---

### 2.6 查詢我的票券

**端點:** `GET /api/ticket/myTickets`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 依照 JWT token 中的 `userId` 取得該使用者持有的所有票券

#### 請求標頭

```
Authorization: Bearer <JWT_TOKEN>
```

#### 回應範例

```json
{
  "success": true,
  "message": null,
  "data": [
    {
      "recipientId": 1001,
      "serialId": 5001,
      "ownerUserId": 123,
      "ownerName": "王小明"
    },
    {
      "recipientId": 1002,
      "serialId": 5002,
      "ownerUserId": 123,
      "ownerName": "王小明"
    }
  ]
}
```

---

### 2.7 生成 QR Code

**端點:** `POST /api/ticket/generateQRCode`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 將多張票券的 `recipientId` 打包生成一個 QR Code 圖片

#### 請求參數 (GenerateQrRequest)

| 欄位名稱              | 型別       | 必填 | 說明                                           |
|----------------------|------------|------|------------------------------------------------|
| `ticketRecipientIds` | `String[]` | ✅   | 受領人 ID 列表 (字串陣列,內容為 `recipientId`) |

#### 請求範例

```json
{
  "ticketRecipientIds": ["1001", "1002", "1003"]
}
```

#### 回應格式

- **Content-Type:** `image/png`
- **Body:** PNG 圖片位元組 (256x256)

---

### 2.8 兌換前查驗

**端點:** `POST /api/ticket/redeemInfo`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 解析前端已解碼的 QR Code 內容,回傳票券狀態與是否可兌換等資訊 (不執行實際兌換)

#### 請求參數 (RedeemInfoRequest)

| 欄位名稱       | 型別     | 必填 | 說明                                                    |
|---------------|----------|------|---------------------------------------------------------|
| `decodedText` | `String` | ✅   | 已解碼的 QR Code 內容 (通常是逗號分隔的 `recipientId` 列表) |
| `storeUserId` | `Long`   | ❌   | 店家使用者 ID (若票券限定店家,需提供此欄位)                |

#### 回應範例 (DecodeQRCodeResponse)

```json
{
  "success": true,
  "message": "查詢成功",
  "data": {
    "valid": true,
    "totalTickets": 3,
    "redeemableTickets": 3,
    "itemName": "50元抵用券",
    "totalAmount": 150,
    "details": [
      {
        "recipientId": 1001,
        "serialNumber": "TKT-20251022-ABC123",
        "status": "REDEEMABLE",
        "ownerName": "王小明"
      }
    ]
  }
}
```

---

### 2.9 執行兌換

**端點:** `POST /api/ticket/redeem`  
**權限:** `ADMIN` 或 `USER`  
**說明:** 執行票券兌換,更新序號狀態為 `REDEEMED`,並遞增發行批次的 `redeemedCount`

#### 請求參數 (RedeemRequest)

| 欄位名稱         | 型別     | 必填 | 說明                                                    |
|-----------------|----------|------|---------------------------------------------------------|
| `decodedText`   | `String` | ✅   | 已解碼的 QR Code 內容 (逗號分隔的 `recipientId` 列表)    |
| `storeUserId`   | `Long`   | ❌   | 店家使用者 ID (若票券限定店家,需提供此欄位)                |
| `operatorUserId`| `Long`   | ❌   | 操作者使用者 ID (記錄於 `ticket_serial.redeemedBy`)      |

#### 回應範例

```json
{
  "success": true,
  "message": "兌換成功",
  "data": null
}
```

---

## 3. 校驗規則與注意事項

### 3.1 建立票券品項 (`POST /api/ticket/items`)

- ✅ `name` 與 `amount` 為必填欄位
- ✅ `expiryDate` 格式必須符合 `yyyy-MM-dd` 或 `yyyy-MM-dd HH:mm:ss`
- ✅ 若 `restrictStore` 為 `true`,建議同時提供 `storeUserId`

### 3.2 發行票券 (`POST /api/ticket/issue`)

- ✅ `itemId` 為必填,且必須存在於 `ticket_item` 中
- ✅ `quantity` 必須 > 0
- ✅ 僅 `ADMIN` 角色可發行票券

### 3.3 領取票券 (`POST /api/ticket/claimOne`)

- ✅ 必須提供有效的 JWT Token (透過 `Authorization: Bearer <token>` 標頭)
- ✅ `itemId` 為必填
- ✅ 系統會自動從 Token 中解析 `userId` 與 `username`
- ✅ 僅能領取尚未被指派 (`ownerUserId` 為 `NULL`) 的票券
- ⚠️ 若該品項無可領取票券,會回傳 `409 Conflict`

### 3.4 兌換相關 (`POST /api/ticket/redeemInfo` 與 `POST /api/ticket/redeem`)

- ✅ 必須提供有效的 JWT Token
- ✅ `decodedText` 為必填,格式通常為逗號分隔的 `recipientId` (例: `"1001,1002,1003"`)
- ✅ 若票券品項設定 `restrictStore = true`,則 `storeUserId` 必須提供且需符合票券設定
- ✅ 序號狀態必須為 `REDEEMABLE` 才可兌換
- ⚠️ 若序號已兌換或過期,會回傳 `409 Conflict`
- ⚠️ `operatorUserId` 為選填,建議提供以記錄兌換操作者

### 3.5 前端實作建議

1. **生成 QR Code 前**:先檢查 `ticketRecipientIds` 陣列不為空
2. **兌換前**:先呼叫 `/api/ticket/redeemInfo` 驗證票券狀態,再呼叫 `/api/ticket/redeem` 執行兌換
3. **錯誤處理**:
   - `400 Bad Request`: 缺少必填欄位或格式錯誤
   - `401 Unauthorized`: JWT Token 無效或未提供
   - `404 Not Found`: 資源不存在 (例:品項 ID 不存在)
   - `409 Conflict`: 狀態衝突 (例:票券已兌換、無可領取票券)
   - `500 Internal Server Error`: 系統錯誤

---

## 4. 範例請求

### 4.1 建立票券品項

```bash
curl -X POST http://localhost:8087/lhu/api/ticket/items \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "100元餐券",
    "amount": 100,
    "restrictStore": true,
    "storeUserId": 456,
    "expiryDate": "2025-12-31"
  }'
```

### 4.2 發行票券

```bash
curl -X POST http://localhost:8087/lhu/api/ticket/issue \
  -H "Authorization: Bearer YOUR_ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "itemId": 1,
    "quantity": 50,
    "notes": "10月份第一批發行"
  }'
```

### 4.3 學生領取票券

```bash
curl -X POST http://localhost:8087/lhu/api/ticket/claimOne \
  -H "Authorization: Bearer YOUR_USER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "itemId": 1
  }'
```

### 4.4 生成 QR Code

```bash
curl -X POST http://localhost:8087/lhu/api/ticket/generateQRCode \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "ticketRecipientIds": ["1001", "1002", "1003"]
  }' \
  --output ticket_qr.png
```

### 4.5 兌換前查驗

```bash
curl -X POST http://localhost:8087/lhu/api/ticket/redeemInfo \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "decodedText": "1001,1002,1003",
    "storeUserId": 456
  }'
```

### 4.6 執行兌換

```bash
curl -X POST http://localhost:8087/lhu/api/ticket/redeem \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "decodedText": "1001,1002,1003",
    "storeUserId": 456,
    "operatorUserId": 789
  }'
```

### 4.7 查詢我的票券

```bash
curl -X GET http://localhost:8087/lhu/api/ticket/myTickets \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 附錄

### A. 資料庫遷移檔案

票券系統的資料表由 Flyway 遷移檔案自動建立:

**檔案路徑:** `src/main/resources/db/migration/V3__Ticket_Tables.sql`

此遷移檔案包含:
- 四張核心資料表的建立語句
- 所有外鍵約束 (關聯至 `users` 表)
- 唯一索引與一般索引
- 檢查約束 (例: `ticket_serial.status` 限定值)

### B. 相關原始碼位置

| 元件           | 檔案路徑                                                           |
|---------------|-------------------------------------------------------------------|
| Controller    | `src/main/java/com/example/lhubackend/ticket/controller/TicketController.java` |
| Service       | `src/main/java/com/example/lhubackend/ticket/service/TicketService.java` |
| Entities      | `src/main/java/com/example/lhubackend/ticket/entity/*`           |
| DTOs          | `src/main/java/com/example/lhubackend/ticket/dto/*`              |
| Repositories  | `src/main/java/com/example/lhubackend/ticket/repository/*`       |

### C. 技術棧

- **框架:** Spring Boot 3.3.5
- **Java 版本:** 17
- **資料庫:** Microsoft SQL Server
- **ORM:** JPA / Hibernate
- **資料庫遷移:** Flyway
- **QR Code 生成/解析:** ZXing 3.5.0
- **認證:** JWT (Spring Security 6)

---

**文件結束**
