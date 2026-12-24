---
name: blogs-system-conventions
description: Project-specific DDD, Package-by-Feature, security, Ghost-style UI, testing, and Git workflow rules for Blogs_System (identity-service, blog-service, engagement-service, apps/web). Always read and follow when implementing features, refactoring, or writing tests in this repository.
---

# Blogs System — Project Engineering Rules

Áp dụng thống nhất cho mọi feature và service trong repository `Blogs_System` (`identity-service`, `blog-service`, `engagement-service`, `apps/web`).

## 1. Kiến trúc & Tổ chức thư mục
- **Package-by-Feature + DDD thực dụng:** gom code theo tên feature (`posts/`, `tags/`, `bookmarks/`, `comments/`, `newsletter/`, `analytics/`, `auth/`, `profile/`, ...).
- Chỉ tạo đủ 4 tầng (`domain`, `application`, `infrastructure`, `interfaces`) khi feature **sở hữu Aggregate/bảng DB riêng**.
- Các thành phần dùng chung giữa nhiều feature đặt trong `shared/`.

## 2. Thiết kế Use Case & Controller
- **1 Use Case = 1 Class** (`*UseCase.java`) — chỉ đảm nhận đúng 1 nghiệp vụ, có comment tiếng Việt ngắn gọn ở đầu class và các hàm/field chính.
- **Controller mỏng:** chỉ validate request, lấy `userId` từ JWT, gọi Use Case và trả `ApiResponse`; mỗi controller chỉ gom 1 nhóm endpoint liên quan (không để 1 controller phình > 5–6 endpoint khác nhóm).

## 3. Domain Model & Xử lý dữ liệu
- Ưu tiên **immutable domain model** với 2 factory rõ ràng:
  - `create(...)`: tạo mới + validate invariant nghiệp vụ.
  - `reconstitute(...)`: dựng lại từ database.
- Các thao tác đổi nội dung/trạng thái trả về bản sao mới (`withXxx(...)`).
- Thiết kế **idempotent** cho các thao tác ghi lặp lại được (add/remove/soft-delete/hide/unhide).
- Ưu tiên **soft delete** khi cần giữ toàn vẹn dữ liệu liên quan (ví dụ comment để không gãy reply cấp 2).

## 4. Giao tiếp giữa các Microservice
- **Không gọi HTTP chéo service trên luồng đọc nóng.**
- Đồng bộ dữ liệu qua **Transactional Outbox → Kafka** (`outbox_events`), và dùng **`UPSERT` có kiểm tra thời gian** (`WHERE EXCLUDED.updated_at >= ...`) để chống event cũ ghi đè event mới.

## 5. Bảo mật & Phân quyền
- Luôn lấy định danh người dùng (`userId`, `authorId`, `reporterId`) từ **JWT subject**, không tin dữ liệu client gửi.
- Gắn `@PreAuthorize("hasAuthority('...')")` rõ ràng cho mọi endpoint cần quyền.
- Validate toàn bộ rule nghiệp vụ ngay tại Use Case (quyền sở hữu, trạng thái hợp lệ, giới hạn cấp bậc, chống tự thao tác sai logic).

## 6. UI / UX & Realtime
- Theo phong cách tối giản của **Ghost**: thoáng mắt, ít nhiễu, thao tác phụ hiện khi hover.
- Mọi thao tác xóa/nguy hiểm phải có **confirm modal**.
- Danh sách dài hỗ trợ **search + filter + phân trang số** (khi phù hợp).
- Với dữ liệu cần tương tác trực tiếp (như comments), cập nhật realtime qua **STOMP WebSocket**.

## 7. Kiểm thử & Chất lượng
- **Unit Test (`*Test.java` — Surefire `mvn test`):** viết **ngay sau mỗi UC**, mục tiêu **≥ 90% JaCoCo line coverage**.
- **Integration Test (`*IT.java` — Failsafe `mvn verify` + Testcontainers):** viết **theo cụm/feature** (không cần mỗi UC lẻ 1 file) để kiểm chứng Flyway + Hibernate `validate`, native SQL thật, RBAC (`401`/`403`/`200`), Redis/Kafka/Outbox. Không ép % coverage cho IT.
  - Trên Docker 29+, cấu hình `<api.version>1.44</api.version>` trong `maven-failsafe-plugin`.
- **Playwright E2E:** cho các luồng người dùng quan trọng trước khi chốt.

## 8. Quy trình làm việc & Git
- Triển khai **từng Use Case một**, build/test xanh ngay sau mỗi bước.
- **Không tự ý commit** — chỉ commit khi người dùng đã xác nhận ổn.
- Mọi commit tuân thủ **Conventional Commits** (`feat(...)`, `fix(...)`, `refactor(...)`, `test(...)`).
- Tuyệt đối không ghi đè chỉnh sửa có sẵn chưa commit của người dùng.

## 9. Thông tin chạy dự án & Lưu ý hạ tầng
- **Java 21 cho Maven:** luôn prefix `JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`.
- **Cổng các service:** `api-gateway: 8000`, `identity-service: 8081`, `notification-service: 8082`, `blog-service: 8083`, `engagement-service: 8084`, `apps/web: 5173`.
- **Databases & Kafka topics:**
  - DB: `blog_db`, `engagement_db`, `keycloak_db`.
  - Topics: `identity.user-events`, `blog.post-events`, `engagement.newsletter-events`.
- **Tài khoản test local (Playwright):** `admin@blogs.local` / `Admin1234` — chạy tuần tự với `--workers=1` để tránh đụng rate limit đăng nhập.
- **API Gateway route ordering:** đặt route cụ thể (VD: `/api/v1/posts/*/comments`) **trước** route wildcard (VD: `/api/v1/posts/**`).
- **Gotcha Spring Boot & `common-*`:**
  - `@EnableJpaRepositories` chỉ scan `"com.blogs.<service>"` (**không** thêm `"com.blogs.common.outbox"` để tránh `BeanDefinitionOverrideException`); `@EntityScan` gồm cả 2.
  - `SecurityConfig` luôn inject `KeycloakJwtAuthenticationConverter` và `JwtDenylistFilter` từ `common-security`.
  - `ApiResponse` ở `com.blogs.common.web.ApiResponse` (`ApiResponse.created(msg, data)`, `ApiResponse.error(status, msg)`).
  - Bảng `outbox_events` dùng đúng cột `aggregate_id UUID`, `payload JSONB`, `published_at TIMESTAMPTZ`.
- **Flyway migration:** có comment tiếng Việt cho từng bảng/cột; mọi thay đổi schema tạo file `V<n+1>__...sql` mới, không sửa file đã migrate.
