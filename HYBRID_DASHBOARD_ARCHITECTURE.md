# 🎨 混合式管理後台架構說明

## 📋 設計概念

採用 **混合式 (共用骨架 + 模組分流)** 設計模式,所有管理員角色共用同一套介面骨架,根據角色權限動態載入不同的功能模組。

## 🏗️ 架構組成

### 1. 統一入口
- **檔案**: `dashboard.html`
- **功能**: 所有管理員 (R1-R4) 統一使用此頁面

### 2. 共用骨架
- 頂部導航欄 (Top Bar)
- 側邊欄選單 (Sidebar)
- 用戶資訊顯示
- 登出按鈕

### 3. 角色配置
每個角色有獨立的配置檔案:

```javascript
const ROLE_CONFIG = {
    'SYSTEM_ADMIN': {
        displayName: '系統管理員',
        color: '#e74c3c',
        menus: [...],  // 該角色可見的選單
        stats: [...]   // 該角色的統計數據
    },
    'CAMPUS_ADMIN': {...},
    'DEPARTMENT_ADMIN': {...},
    'TEACHER_STAFF': {...}
}
```

## 🎭 角色權限對應

### R1 - 系統管理員 (SYSTEM_ADMIN)
**權限範圍**: 全系統

**選單功能**:
- 📊 儀表板總覽
- 👥 用戶管理
- 🔐 權限管理
- ⚙️ 系統設定
- 📝 操作日誌
- 🏫 校區管理
- 🏢 系所管理
- 💾 資料備份

**統計資訊**:
- 系統用戶總數
- 活躍會話數
- 系統健康度
- 今日操作次數

### R2 - 校區管理員 (CAMPUS_ADMIN)
**權限範圍**: 單一校區

**選單功能**:
- 📊 校區儀表板
- 🏢 建築物管理
- 🛠️ 設施管理
- 🔧 報修管理
- 📅 活動管理
- 📢 公告管理

**統計資訊**:
- 校區學生數
- 建築物數量
- 待處理報修
- 本月活動數

### R3 - 系所管理員 (DEPARTMENT_ADMIN)
**權限範圍**: 單一系所

**選單功能**:
- 📊 系所儀表板
- 🎓 學生管理
- 👨‍🏫 教師管理
- 📚 課程管理
- 📊 出勤統計
- 📈 成績統計

**統計資訊**:
- 系所學生數
- 任課教師數
- 開設課程數
- 平均出勤率

### R4 - 教職員 (TEACHER_STAFF)
**權限範圍**: 自己的課程

**選單功能**:
- 📊 我的課程
- 📚 課程列表
- ✅ 點名簽到
- 📝 成績管理
- 📊 投票問卷
- 📢 課程公告

**統計資訊**:
- 我的課程數
- 總學生數
- 待批改作業
- 本週投票數

### R5 - 學生 (STUDENT)
**處理方式**: 自動重導向至 `student-dashboard.html`

## 🔄 登入流程

```
用戶登入 (index.html)
    ↓
驗證成功,取得 role
    ↓
角色判斷:
    ├─ R1-R4 (管理員) → dashboard.html (混合式儀表板)
    │   ↓
    │   讀取 ROLE_CONFIG[role]
    │   ↓
    │   渲染對應的選單和統計數據
    │
    └─ R5 (學生) → student-dashboard.html (原學生頁面)
```

## 📂 檔案結構

```
src/main/resources/static/
├── index.html                    # 登入頁面
├── dashboard.html               # 混合式管理後台 (新)
├── admin-dashboard.html         # 舊管理員頁面 (保留)
├── student-dashboard.html       # 學生頁面 (保留)
└── modules/                     # 功能模組 (未來擴展)
    ├── user-management.js
    ├── role-management.js
    ├── course-management.js
    └── ...
```

## 🎨 介面組成

### 1. 側邊欄 (Sidebar)
- **固定寬度**: 260px
- **內容**:
  - Logo 和系統名稱
  - 當前用戶資訊 + 角色徽章
  - 動態選單 (根據角色載入)

### 2. 頂部導航 (Top Bar)
- **內容**:
  - 當前頁面標題 + 麵包屑
  - 用戶頭像 + 姓名 + 角色
  - 登出按鈕

### 3. 主要內容區 (Main Content)
- **歡迎卡片**: 個人化歡迎訊息
- **統計卡片網格**: 4 個統計卡片 (根據角色顯示不同數據)
- **模組內容區**: 動態載入功能模組

## 🔧 核心函數

### 初始化流程
```javascript
initializeDashboard()
    ├─ checkAuth()              // 檢查認證 token
    ├─ loadUserInfo()           // 載入用戶資訊
    ├─ renderUserInterface()    // 渲染用戶介面
    ├─ renderSidebarMenu()      // 渲染側邊欄選單
    ├─ renderStatistics()       // 渲染統計卡片
    └─ loadModule('dashboard')  // 載入預設模組
```

### 主要函數說明

| 函數名稱 | 功能說明 |
|---------|---------|
| `checkAuth()` | 驗證 JWT Token 和角色權限 |
| `loadUserInfo()` | 從 localStorage 或 API 載入用戶資訊 |
| `renderUserInterface()` | 渲染頂部和側邊欄的用戶資訊 |
| `renderSidebarMenu()` | 根據 `ROLE_CONFIG` 動態生成選單 |
| `renderStatistics()` | 根據 `ROLE_CONFIG` 動態生成統計卡片 |
| `loadModule(name)` | 載入指定的功能模組 |
| `logout()` | 清除 localStorage 並登出 |

## 🚀 使用方式

### 測試登入

使用以下測試帳號登入查看不同角色的介面:

| 帳號 | 密碼 | 角色 | 說明 |
|-----|------|------|------|
| admin | admin123 | SYSTEM_ADMIN | 系統管理員 (完整權限) |
| campus | campus123 | CAMPUS_ADMIN | 校區管理員 |
| dept | dept123 | DEPARTMENT_ADMIN | 系所管理員 |
| teacher | teacher123 | TEACHER_STAFF | 教職員 |
| student | student123 | STUDENT | 學生 (導向學生頁面) |

### 測試步驟

1. 打開 `http://localhost:8087/lhu/index.html`
2. 使用上述測試帳號登入
3. 觀察不同角色顯示的選單和統計數據
4. 點擊側邊欄選單測試切換功能

## 🎯 優勢

### ✅ 開發效率
- **單一頁面維護**: 共用骨架只需維護一份代碼
- **模組化設計**: 新功能只需添加到對應角色配置
- **易於擴展**: 新增角色只需添加配置物件

### ✅ 用戶體驗
- **統一介面**: 所有管理員看到相同的設計風格
- **角色區分**: 通過顏色和選單區分不同角色
- **流暢切換**: 載入速度快,無需跳轉頁面

### ✅ 安全性
- **前端權限控制**: 選單根據角色動態生成
- **後端驗證**: 每個 API 請求仍需後端驗證權限
- **JWT Token**: 使用無狀態認證機制

## 🔮 未來擴展

### 階段 1: 完善核心模組 (當前)
- [x] 統一認證和角色判斷
- [x] 動態選單生成
- [x] 基礎統計卡片
- [ ] 實際功能模組開發

### 階段 2: 模組化開發
- [ ] 用戶管理模組 (`user-management.js`)
- [ ] 權限管理模組 (`role-management.js`)
- [ ] 課程管理模組 (`course-management.js`)
- [ ] 報修管理模組 (`repair-management.js`)

### 階段 3: 高級功能
- [ ] 動態載入外部 JS 模組
- [ ] 模組間通訊機制
- [ ] 即時通知系統
- [ ] 數據圖表整合

### 階段 4: 效能優化
- [ ] 懶加載 (Lazy Loading)
- [ ] 模組快取機制
- [ ] 漸進式 Web 應用 (PWA)

## 📝 開發指南

### 新增功能模組

1. **在 ROLE_CONFIG 中添加選單項**:
```javascript
{
    id: 'new-feature',
    icon: '🆕',
    label: '新功能',
    module: 'new-feature'
}
```

2. **創建模組檔案** (未來):
```javascript
// modules/new-feature.js
export function render(container) {
    container.innerHTML = `
        <div class="module-content">
            <h2>新功能</h2>
            <!-- 功能內容 -->
        </div>
    `;
}
```

3. **在 loadModule() 中處理**:
```javascript
case 'new-feature':
    import('./modules/new-feature.js').then(module => {
        module.render(moduleContent);
    });
    break;
```

### 新增角色

在 `ROLE_CONFIG` 中添加新的角色配置:

```javascript
'NEW_ROLE': {
    displayName: '新角色名稱',
    color: '#顏色代碼',
    menus: [
        { section: '分類名稱', items: [...] }
    ],
    stats: [
        { label: '統計1', value: '數值', icon: '圖標', color: '顏色' }
    ]
}
```

## 🐛 已知問題

### 目前狀態
- ✅ 基礎骨架完成
- ✅ 角色配置完成
- ✅ 動態選單完成
- ⚠️ 功能模組尚未開發 (顯示「開發中」)

### 待完成
- [ ] 實際功能模組開發
- [ ] API 整合
- [ ] 資料即時更新
- [ ] 響應式設計優化

## 📞 技術支援

如需修改或擴展功能,請參考:
- `dashboard.html` - 主頁面
- `JWT_AUTHENTICATION_GUIDE.md` - 認證機制說明
- `RBAC_TEST_ACCOUNTS.md` - 測試帳號資訊

---

**建立日期**: 2025-10-27  
**設計模式**: 混合式 (共用骨架 + 模組分流)  
**技術棧**: 純 JavaScript + HTML + CSS (無框架依賴)
