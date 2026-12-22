# Keycloak IAM Configuration (`blogs-system`)

Tài liệu giải thích chi tiết từng dòng cấu hình trong [realm-export.json](./realm-export.json), tương ứng với các Use Cases `UC-07` → `UC-17` trong [use-case.md](../../docs/use-case.md).

> **Lưu ý:** File JSON không hỗ trợ comment (`//`) và Keycloak từ chối các field không hợp lệ khi chạy `--import-realm`. Vì vậy mọi giải thích được ghi tập trung tại đây.

---

## Bước 1: Realm & Login Settings

| Key | Giá trị | Công dụng |
|---|---|---|
| `realm` | `"blogs-system"` | Tên định danh của Realm (dùng trong URL `/realms/blogs-system`), tách biệt với realm `master`. |
| `enabled` | `true` | Kích hoạt realm ngay sau khi import để có thể đăng nhập và cấp token. |
| `displayName` | `"Blogs System"` | Tên hiển thị trên giao diện đăng nhập Keycloak. |
| `registrationAllowed` | `false` | Tắt form tự đăng ký trực tiếp của Keycloak — `UC-07` đi qua `identity-service` để validate, rate limit (Resilience4j) và đồng bộ sang `identity_db`. |
| `loginWithEmailAllowed` | `true` | Cho phép người dùng đăng nhập bằng email (`UC-10`, `UC-11`). |
| `registrationEmailAsUsername` | `true` | Dùng email làm `username` duy nhất của tài khoản. |
| `duplicateEmailsAllowed` | `false` | Không cho phép 2 tài khoản dùng chung 1 email (`UC-07`). |
| `verifyEmail` | `true` | Yêu cầu xác thực email (`UC-08`, `UC-09`). |
| `resetPasswordAllowed` | `true` | Bật tính năng quên mật khẩu qua email (`UC-14`, `UC-15`). |
| `rememberMe` | `true` | Hiển thị tùy chọn Remember Me trên trang đăng nhập (`UC-10`). |

---

## Bước 2: Password Policy & Brute-Force Protection

| Key | Giá trị | Công dụng |
|---|---|---|
| `passwordPolicy` | `"length(8) and digits(1) and lowerCase(1) and notEmail(undefined) and passwordHistory(3)"` | Mật khẩu ≥ 8 ký tự, có ít nhất 1 chữ số, 1 chữ cái, không trùng email, không lặp 3 mật khẩu gần nhất (`UC-07`, `UC-15`, `UC-17`). |
| `bruteForceProtected` | `true` | Bật khóa tạm tài khoản khi đăng nhập sai liên tiếp (`UC-10`, `UC-11`). |
| `failureFactor` | `5` | Tối đa 5 lần đăng nhập sai trước khi khóa. |
| `waitIncrementSeconds` | `900` | Khóa tạm 15 phút (900 giây). |
| `maxFailureWaitSeconds` | `900` | Thời gian khóa tối đa 15 phút. |
| `quickLoginCheckMilliSeconds` | `1000` | Ngưỡng phát hiện gửi request đăng nhập liên tiếp quá nhanh (1 giây). |

---

## Bước 3: Session & Token Lifespans

| Key | Giá trị | Công dụng |
|---|---|---|
| `accessTokenLifespan` | `900` (15 phút) | Access Token ngắn hạn, giảm rủi ro lộ token. |
| `ssoSessionIdleTimeout` | `86400` (24 giờ) | Timeout khi không hoạt động (`remember_me = false`, `UC-10`). |
| `ssoSessionMaxLifespan` | `86400` (24 giờ) | Thời hạn tối đa của phiên thường. |
| `ssoSessionIdleTimeoutRememberMe` | `2592000` (30 ngày) | Timeout khi chọn Remember Me (`UC-10`). |
| `ssoSessionMaxLifespanRememberMe` | `2592000` (30 ngày) | Thời hạn tối đa của phiên Remember Me. |
| `revokeRefreshToken` | `true` | Bật Refresh Token Rotation (`UC-10`, `UC-13`). |
| `refreshTokenMaxReuse` | `0` | Không cho phép dùng lại Refresh Token cũ (chống replay attack). |
| `actionTokenGeneratedByAdminLifespan` | `86400` (24 giờ) | Thời hạn link xác thực email (`UC-08`, `UC-09`). |
| `actionTokenGeneratedByUserLifespan` | `1800` (30 phút) | Thời hạn link đặt lại mật khẩu (`UC-14`, `UC-15`). |

---

## Bước 4: Realm Roles & Permissions (Composite RBAC)

Sử dụng **Keycloak Composite Roles** để JWT mang sẵn cả **Role** (`member`, `admin`) lẫn **Permission** (`<resource>:<action>`), giúp mọi microservice kiểm tra quyền stateless mà không cần query DB.

| Role | Loại | Kế thừa / Permissions |
|---|---|---|
| `member` | Composite Role | `profile:write`, `bookmark:write`, `comment:write`, `comment:report` |
| `admin` | Composite Role | Kế thừa `member` + `analytics:read`, `post:write`, `page:write`, `tag:write`, `media:write`, `comment:moderate`, `user:manage`, `newsletter:manage`, `settings:write` |

Trong Spring Boot (`identity-service` và các service sau), `JwtAuthenticationConverter` sẽ map `realm_access.roles` thành:
- `ROLE_MEMBER`, `ROLE_ADMIN` (khi kiểm tra `hasRole(...)`)
- `profile:write`, `post:write`, ... (khi kiểm tra `hasAuthority(...)`)

---

## Bước 5: Clients & Service Account Permissions

| Client ID | Loại | Flow / Cấu hình chính | Công dụng |
|---|---|---|---|
| `blogs-web` | Public | Authorization Code + **PKCE `S256`**, `directAccessGrantsEnabled: false` | Giao diện Reader (`http://localhost:3000/*`, `http://localhost:5173/*`). |
| `blogs-admin` | Public | Authorization Code + **PKCE `S256`**, `client.session.max.lifespan: 604800` (7 ngày) | Giao diện Admin (`UC-11`), tách riêng policy/TTL tối đa 7 ngày. |
| `identity-service` | Confidential | `serviceAccountsEnabled: true`, `directAccessGrantsEnabled: true`, secret dev: `identity-service-dev-secret` | Backend gọi Keycloak Admin API và proxy đăng nhập BFF (`UC-10`, `UC-11`, `UC-13`, `UC-17`). |

**Quyền Service Account (`service-account-identity-service` → `realm-management`):**
- `manage-users` — tạo/cập nhật/khóa user, đổi mật khẩu, gửi email xác thực, thu hồi session (`UC-07`, `UC-13`, `UC-17`).
- `view-users`, `query-users` — tra cứu thông tin user.
- `view-realm` — đọc metadata của realm.

---

## Bước 6: SMTP Server (Mailpit)

| Key | Giá trị | Công dụng |
|---|---|---|
| `host` | `"mailpit"` | Tên container SMTP trong Docker network `blogs-network`. |
| `port` | `"1025"` | Cổng SMTP của Mailpit (xem email tại `http://localhost:8025`). |
| `from` | `"noreply@blogs.local"` | Địa chỉ người gửi cho email xác thực & quên mật khẩu (`UC-08`, `UC-09`, `UC-14`). |
| `fromDisplayName` | `"Blogs System"` | Tên hiển thị người gửi. |
| `ssl`, `starttls`, `auth` | `"false"` | Tắt TLS/auth ở môi trường local dev. |

---

## Bước 7: Identity Providers (OAuth2 — Google & GitHub)

| Alias | `providerId` | `enabled` | `defaultScope` | Công dụng |
|---|---|---|---|---|
| `google` | `google` | `false` | `openid email profile` | Placeholder cho đăng nhập Google (`UC-12`). |
| `github` | `github` | `false` | `read:user user:email` | Placeholder cho đăng nhập GitHub (`UC-12`). |

Khi có Client ID & Secret thật, cập nhật trong Keycloak Admin Console (**Identity providers**) hoặc thay giá trị placeholder rồi bật `enabled: true`.

---

## Tự động đồng bộ cấu hình (`keycloak-config-cli`)

Service `keycloak-config-cli` trong `infra/docker-compose.yml` tự động đọc [realm-export.json](./realm-export.json) và cập nhật/merge thay đổi vào Keycloak **mà không xóa user hay dữ liệu hiện có** (`no-delete`).

Mỗi khi bạn sửa `realm-export.json`, chỉ cần chạy:
```bash
docker compose -f infra/docker-compose.yml up keycloak-config-cli
```
