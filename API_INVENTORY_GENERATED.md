# API Inventory (Generated)

- Generated at: 2025-10-20T00:00:00+08:00
- App base context-path: /lhu/
- Note: The paths below are listed as relative (no context-path) and absolute (with /lhu/). Security is inferred from method/class annotations and SecurityConfig; when in doubt, prefer actual runtime.

## Flat list (sorted) — Method | Relative path | Absolute path | Security

```
DELETE | /api/avatar | /lhu/api/avatar | auth
GET    | /api/avatar | /lhu/api/avatar | auth
GET    | /api/avatar/{username} | /lhu/api/avatar/{username} | public (no web permitAll, but usable without token only if allowed upstream)
POST   | /api/avatar/batch | /lhu/api/avatar/batch | auth
POST   | /api/avatar/upload | /lhu/api/avatar/upload | auth

POST   | /api/auth/forgotPassword | /lhu/api/auth/forgotPassword | public
GET    | /api/auth/captcha | /lhu/api/auth/captcha | public
GET    | /api/auth/validate | /lhu/api/auth/validate | public
GET    | /api/auth/validateResetToken | /lhu/api/auth/validateResetToken | public
POST   | /api/auth/login | /lhu/api/auth/login | public
POST   | /api/auth/logout | /lhu/api/auth/logout | public
POST   | /api/auth/register | /lhu/api/auth/register | public
POST   | /api/auth/resetPassword | /lhu/api/auth/resetPassword | public
PUT    | /api/auth/updatePassword | /lhu/api/auth/updatePassword | public
GET    | /api/auth/userInfo | /lhu/api/auth/userInfo | public
POST   | /api/auth/admin-login | /lhu/api/auth/admin-login | public
GET    | /api/auth/test-password-debug | /lhu/api/auth/test-password-debug | public
GET    | /api/auth/bcrypt-tool | /lhu/api/auth/bcrypt-tool | public

POST   | /api/captcha/verify | /lhu/api/captcha/verify | public
GET    | /api/captcha/generate | /lhu/api/captcha/generate | public

DELETE | /api/contact/records/{recordId} | /lhu/api/contact/records/{recordId} | auth (USER/ADMIN)
GET    | /api/contact/records/exists | /lhu/api/contact/records/exists | auth (USER/ADMIN)
GET    | /api/contact/records/item/{itemId} | /lhu/api/contact/records/item/{itemId} | auth (USER/ADMIN)
GET    | /api/contact/records/user/{userId} | /lhu/api/contact/records/user/{userId} | auth (USER/ADMIN)
POST   | /api/contact/records | /lhu/api/contact/records | auth (USER/ADMIN)
PUT    | /api/contact/records/{recordId}/status | /lhu/api/contact/records/{recordId}/status | auth (USER/ADMIN)
PUT    | /api/contact/records/batch-status | /lhu/api/contact/records/batch-status | auth (USER/ADMIN)
GET    | /api/contact/statistics/item/{itemId} | /lhu/api/contact/statistics/item/{itemId} | auth (USER/ADMIN)
GET    | /api/contact/statistics/user/{userId} | /lhu/api/contact/statistics/user/{userId} | auth (USER/ADMIN)
GET    | /api/contact/admin/unnotified | /lhu/api/contact/admin/unnotified | admin

GET    | /api/database/info | /lhu/api/database/info | public
GET    | /api/database/test | /lhu/api/database/test | public

DELETE | /api/files/{fileName} | /lhu/api/files/{fileName} | auth
GET    | /api/files/exists/{fileName} | /lhu/api/files/exists/{fileName} | auth
GET    | /api/files/image/{fileName} | /lhu/api/files/image/{fileName} | auth
POST   | /api/files/upload | /lhu/api/files/upload | auth
POST   | /api/files/upload-multiple | /lhu/api/files/upload-multiple | auth

GET    | /api/health | /lhu/api/health | public
GET    | /api/hello | /lhu/api/hello | public

DELETE | /api/market-items/items/{itemId} | /lhu/api/market-items/items/{itemId} | auth (USER/ADMIN)
GET    | /api/market-items | /lhu/api/market-items | auth (USER/ADMIN)
GET    | /api/market-items/{itemId} | /lhu/api/market-items/{itemId} | auth (USER/ADMIN)
PUT    | /api/market-items/{itemId}/image | /lhu/api/market-items/{itemId}/image | auth (USER/ADMIN)
PUT    | /api/market-items/{itemId}/status | /lhu/api/market-items/{itemId}/status | auth (USER/ADMIN)
POST   | /api/market-items | /lhu/api/market-items | auth (USER/ADMIN) multipart/form-data
PUT    | /api/market-items | /lhu/api/market-items | auth (USER/ADMIN) multipart/form-data
GET    | /api/market-items/items/{itemId} | /lhu/api/market-items/items/{itemId} | auth (USER/ADMIN)
POST   | /api/market-items/items/list | /lhu/api/market-items/items/list | auth (USER/ADMIN)
GET    | /api/market-items/statistics | /lhu/api/market-items/statistics | auth (USER/ADMIN)
POST   | /api/market-items/admin/query | /lhu/api/market-items/admin/query | admin
PUT    | /api/market-items/admin/status | /lhu/api/market-items/admin/status | admin
GET    | /api/market-items/images/{imageName}/base64 | /lhu/api/market-items/images/{imageName}/base64 | auth (USER/ADMIN)
POST   | /api/market-items/images/upload-base64 | /lhu/api/market-items/images/upload-base64 | auth (USER/ADMIN)

GET    | /api/network/info | /lhu/api/network/info | auth
GET    | /api/network/test | /lhu/api/network/test | auth

POST   | /api/orders | /lhu/api/orders | auth (USER/ADMIN)
GET    | /api/orders | /lhu/api/orders | auth (USER/ADMIN)
GET    | /api/orders/{orderId} | /lhu/api/orders/{orderId} | auth (USER/ADMIN)
GET    | /api/orders/detail/{orderId} | /lhu/api/orders/detail/{orderId} | auth (USER/ADMIN)
PUT    | /api/orders/{orderId}/status | /lhu/api/orders/{orderId}/status | auth (USER/ADMIN)
GET    | /api/orders/statistics | /lhu/api/orders/statistics | auth (USER/ADMIN)
GET    | /api/orders/admin | /lhu/api/orders/admin | public (temporarily open via web security)
GET    | /api/orders/admin/all | /lhu/api/orders/admin/all | admin
GET    | /api/orders/admin/all/page | /lhu/api/orders/admin/all/page | admin
GET    | /api/orders/admin/detail/{orderId} | /lhu/api/orders/admin/detail/{orderId} | admin
PUT    | /api/orders/admin/{orderId}/status | /lhu/api/orders/admin/{orderId}/status | admin

POST   | /api/polls | /lhu/api/polls | auth (USER/ADMIN)
GET    | /api/polls | /lhu/api/polls | auth (USER/ADMIN)
GET    | /api/polls/active | /lhu/api/polls/active | auth (USER/ADMIN)
GET    | /api/polls/my-votes | /lhu/api/polls/my-votes | auth (USER/ADMIN)
GET    | /api/polls/{pollId} | /lhu/api/polls/{pollId} | auth (USER/ADMIN)
GET    | /api/polls/{pollId}/results | /lhu/api/polls/{pollId}/results | auth (USER/ADMIN)
PUT    | /api/polls/{pollId}/status | /lhu/api/polls/{pollId}/status | admin
DELETE | /api/polls/{pollId} | /lhu/api/polls/{pollId} | admin
POST   | /api/polls/vote | /lhu/api/polls/vote | auth (USER/ADMIN or anonymous vote handling)

POST   | /api/posts | /lhu/api/posts | auth (USER)
POST   | /api/posts/update | /lhu/api/posts/update | auth (USER)
POST   | /api/posts/getPosts | /lhu/api/posts/getPosts | auth (USER)
POST   | /api/posts/toggleLike | /lhu/api/posts/toggleLike | auth (USER)
POST   | /api/posts/createReply | /lhu/api/posts/createReply | auth (USER)
POST   | /api/posts/closeApply | /lhu/api/posts/closeApply | auth (USER)

DELETE | /api/repairs/{repairId} | /lhu/api/repairs/{repairId} | auth (USER/ADMIN)
GET    | /api/repairs | /lhu/api/repairs | auth (USER/ADMIN)
GET    | /api/repairs/admin | /lhu/api/repairs/admin | admin
GET    | /api/repairs/category/{category} | /lhu/api/repairs/category/{category} | auth (USER/ADMIN)
GET    | /api/repairs/my | /lhu/api/repairs/my | auth (USER/ADMIN)
POST   | /api/repairs | /lhu/api/repairs | auth (USER/ADMIN)
GET    | /api/repairs/search | /lhu/api/repairs/search | auth (USER/ADMIN)
GET    | /api/repairs/statistics | /lhu/api/repairs/statistics | admin
GET    | /api/repairs/status/{status} | /lhu/api/repairs/status/{status} | auth (USER/ADMIN)
GET    | /api/repairs/time-range | /lhu/api/repairs/time-range | auth (USER/ADMIN)
GET    | /api/repairs/today | /lhu/api/repairs/today | auth (USER/ADMIN)
GET    | /api/repairs/{repairId} | /lhu/api/repairs/{repairId} | auth (USER/ADMIN)
PUT    | /api/repairs/{repairId}/status | /lhu/api/repairs/{repairId}/status | auth (USER/ADMIN)
PUT    | /api/repairs/admin/{repairId}/status | /lhu/api/repairs/admin/{repairId}/status | admin

GET    | /api/students/verify | /lhu/api/students/verify | auth (USER/ADMIN)
POST   | /api/students/{id}/qrcode | /lhu/api/students/{id}/qrcode | auth (USER/ADMIN)
GET    | /api/students/{id}/qrcode | /lhu/api/students/{id}/qrcode | auth (USER/ADMIN)

GET    | /api/test/bcrypt | /lhu/api/test/bcrypt | public
GET    | /api/test/generate-bcrypt | /lhu/api/test/generate-bcrypt | public

GET    | /api/users | /lhu/api/users | admin (class-level)
GET    | /api/users/{id} | /lhu/api/users/{id} | admin (class-level)
GET    | /api/users/username/{username} | /lhu/api/users/username/{username} | admin (class-level)
POST   | /api/users | /lhu/api/users | admin (class-level)
PUT    | /api/users/{id} | /lhu/api/users/{id} | admin (class-level)
DELETE | /api/users/{id} | /lhu/api/users/{id} | admin (class-level)
PUT    | /api/users/{id}/toggle-status | /lhu/api/users/{id}/toggle-status | admin (class-level)
PUT    | /api/users/{id}/enable | /lhu/api/users/{id}/enable | admin (class-level)
PUT    | /api/users/{id}/disable | /lhu/api/users/{id}/disable | admin (class-level)
PUT    | /api/users/{id}/reset-password | /lhu/api/users/{id}/reset-password | admin (class-level)
GET    | /api/users/search | /lhu/api/users/search | admin (class-level)
GET    | /api/users/statistics | /lhu/api/users/statistics | admin (class-level)
POST   | /api/users/init-admin | /lhu/api/users/init-admin | public (web permitAll); note: class PreAuthorize requires ADMIN
GET    | /api/users/debug-db | /lhu/api/users/debug-db | public (web permitAll); note: class PreAuthorize requires ADMIN
GET    | /api/users/test-password/{studentId}/{password} | /lhu/api/users/test-password/{studentId}/{password} | admin (class-level)

GET    | /api/admin/users/{userId}/activity | /lhu/api/admin/users/{userId}/activity | admin

POST   | /api/admin/tools/fix-password | /lhu/api/admin/tools/fix-password | public (one-off tool)
GET    | /api/admin/tools/check-password/{studentId} | /lhu/api/admin/tools/check-password/{studentId} | public (one-off tool)

POST   | /api/admin/fix-unicode-complete | /lhu/api/admin/fix-unicode-complete | public (one-off)
POST   | /api/admin/fix-user-schema | /lhu/api/admin/fix-user-schema | public (one-off)
POST   | /api/admin/fix-hibernate-ddl-issues | /lhu/api/admin/fix-hibernate-ddl-issues | public (one-off)
POST   | /api/admin/debug-login | /lhu/api/admin/debug-login | public (one-off)
```

## Grouped by controller

- AuthController (/api/auth) — public
  - GET /captcha
  - POST /login
  - POST /register
  - POST /logout
  - GET /validate
  - PUT /updatePassword
  - GET /userInfo
  - POST /forgotPassword
  - POST /resetPassword
  - GET /validateResetToken
  - POST /admin-login
  - GET /test-password-debug
  - GET /bcrypt-tool

- CaptchaController (/api/captcha) — public
  - GET /generate
  - POST /verify

- UserController (/api/users) — admin (class-level), with two endpoints permitted by web security
  - POST /init-admin (web permitAll; method still under class-level PreAuthorize)
  - GET /debug-db (web permitAll; method still under class-level PreAuthorize)
  - GET /test-password/{studentId}/{password}
  - GET /
  - GET /{id}
  - GET /username/{username}
  - POST /
  - PUT /{id}
  - DELETE /{id}
  - PUT /{id}/toggle-status
  - PUT /{id}/enable
  - PUT /{id}/disable
  - PUT /{id}/reset-password
  - GET /search
  - GET /statistics

- StudentQRCodeController (/api/students) — auth (USER/ADMIN)
  - POST /{id}/qrcode
  - GET /{id}/qrcode
  - GET /verify

- PollController (/api/polls) — auth; some admin-only
  - POST /
  - GET /
  - GET /{pollId}
  - POST /vote
  - GET /{pollId}/results
  - PUT /{pollId}/status (admin)
  - DELETE /{pollId} (admin)
  - GET /active
  - GET /my-votes
  - GET /statistics (admin)

- RepairController (/api/repairs) — auth; some admin-only
  - POST /
  - GET /{repairId}
  - GET /admin (admin)
  - GET /my
  - GET /
  - GET /status/{status}
  - PUT /admin/{repairId}/status (admin)
  - PUT /{repairId}/status
  - GET /search
  - GET /category/{category}
  - GET /today
  - GET /time-range
  - DELETE /{repairId}
  - GET /statistics (admin)

- PostController (/api/posts) — auth (USER)
  - POST /
  - POST /update
  - POST /getPosts
  - POST /toggleLike
  - POST /createReply
  - POST /closeApply

- MarketItemController (/api/market-items) — auth; admin sub-paths
  - POST / (multipart)
  - PUT / (multipart)
  - PUT /{itemId}/image (multipart)
  - GET /items/{itemId}
  - POST /items/list
  - DELETE /items/{itemId}
  - GET /statistics
  - GET /
  - GET /{itemId}
  - PUT /{itemId}/status
  - DELETE /{itemId}
  - POST /admin/query (admin)
  - PUT /admin/status (admin)
  - GET /images/{imageName}/base64
  - POST /images/upload-base64

- ItemContactController (/api/contact) — auth; one admin endpoint
  - POST /records
  - GET /records/item/{itemId}
  - GET /records/user/{userId}
  - PUT /records/{recordId}/status
  - GET /records/exists
  - DELETE /records/{recordId}
  - PUT /records/batch-status
  - GET /statistics/item/{itemId}
  - GET /statistics/user/{userId}
  - GET /admin/unnotified (admin)

- OrderController (/api/orders) — auth; several admin endpoints
  - POST /
  - GET /
  - GET /{orderId}
  - GET /detail/{orderId}
  - PUT /{orderId}/status
  - GET /statistics
  - GET /admin (temporarily public via web security)
  - GET /admin/all (admin)
  - GET /admin/all/page (admin)
  - GET /admin/detail/{orderId} (admin)
  - PUT /admin/{orderId}/status (admin)

- FileController (/api/files) — auth
  - POST /upload
  - POST /upload-multiple
  - DELETE /{fileName}
  - GET /image/{fileName}
  - GET /exists/{fileName}

- AvatarController (/api/avatar) — auth
  - POST /upload
  - GET /
  - GET /{username}
  - POST /batch
  - DELETE /

- DatabaseController (/api/database) — public
  - GET /info
  - GET /test

- HelloController (/api) — public
  - GET /hello
  - GET /health

- NetworkController (/api/network) — auth
  - GET /info
  - GET /test

- AdminToolsController (/api/admin/tools) — public (one-off tools)
  - POST /fix-password
  - GET /check-password/{studentId}

- UnicodeFixController (/api/admin) — public (one-off tools)
  - POST /fix-unicode-complete
  - POST /fix-user-schema
  - POST /fix-hibernate-ddl-issues
  - POST /debug-login

- TestController (/api/test) — public
  - GET /bcrypt
  - GET /generate-bcrypt

- AdminUserActivityController (/api/admin/users) — admin
  - GET /{userId}/activity

- StudentProfileController — no endpoints (file currently empty)
- AdminController — no endpoints (file currently empty)

## Notes
- Absolute path = server.servlet.context-path + relative path; current context-path: /lhu/.
- Security flags are inferred:
  - public: explicitly permitted in SecurityConfig
  - auth: requires authentication; some endpoints further require roles via @PreAuthorize
  - admin: requires ADMIN role (method/class-level)
- Some web-security permitAll exceptions exist for tooling (e.g., /api/admin/tools/**, several /api/admin/* fixes, /api/orders/admin), intended for one-off operations; consider disabling in production.
- There is a small mismatch in SecurityConfig patterns for new routes that already include context-path in matchers (e.g., 
  "/lhu/api/posts/**"), while controllers map to "/api/posts"; effective enforcement still applies due to anyRequest().authenticated, but pattern cleanup is suggested for clarity.
