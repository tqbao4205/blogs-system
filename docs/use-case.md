# Roles, RBAC & Use Cases

> Tài liệu này quản lý danh mục **79 Use Cases nguyên tử** (1 Use Case = 1 hành động độc lập) được chia thuần theo **16 nhóm chức năng (domain)** và thảo luận chốt chi tiết từng Use Case một.
> Trạng thái: `[ ]` Chưa thảo luận | `[/]` Đang thảo luận | `[x]` Đã chốt chi tiết.

---

## 1. Hệ thống vai trò (Roles)

| Role | Mô tả | Cách khởi tạo |
|---|---|---|
| **Guest** | Độc giả chưa đăng nhập | Mặc định cho mọi truy cập công khai |
| **Member** | Độc giả đã có tài khoản | Tự đăng ký qua Email+Password hoặc OAuth (Google/GitHub) |
| **Admin (Owner)** | Chủ blog (1–2 tài khoản ngang quyền quản trị) | Khởi tạo qua CLI/Seed ban đầu hoặc do Admin hiện tại tạo |
| **System Worker** | Tiến trình chạy nền (Scheduler & Async Queue) | Chạy tự động bởi hạ tầng Backend |

---

## 2. Ma trận phân quyền (RBAC Matrix)

| Chức năng / Tài nguyên | Guest | Member | Admin |
|---|:---:|:---:|:---:|
| Đọc bài viết / trang tĩnh đã `published`, lọc Tag, tìm kiếm, RSS, Sitemap | ✅ | ✅ | ✅ |
| Đăng ký nhận Newsletter (double opt-in) & 1-click Unsubscribe | ✅ | ✅ | ✅ |
| Đăng ký / Đăng nhập (Email+Password, Google, GitHub) & Quên mật khẩu | ✅ | ✅ | ✅ |
| Quản lý Profile cá nhân, đổi mật khẩu, bật/tắt nhận Newsletter | ❌ | ✅ | ✅ |
| Lưu / Bỏ lưu bài viết (Bookmarks) | ❌ | ✅ | ✅ |
| Đăng bình luận & trả lời 2 cấp (cần email đã xác thực) | ❌ | ✅ | ✅ |
| Sửa / Xóa bình luận của chính mình | ❌ | ✅ | ✅ |
| Báo cáo (Report) bình luận vi phạm | ❌ | ✅ | ✅ |
| Truy cập Admin Dashboard & xem thống kê Analytics | ❌ | ❌ | ✅ |
| CRUD Posts, Pages, Tags, Media, Revisions, Preview Draft | ❌ | ❌ | ✅ |
| Publish / Schedule bài viết & kích hoạt gửi Newsletter | ❌ | ❌ | ✅ |
| Kiểm duyệt (Ẩn/Hiện/Xóa) mọi bình luận & xử lý Report | ❌ | ❌ | ✅ |
| Quản lý danh sách Members (khóa/mở khóa tài khoản spam) | ❌ | ❌ | ✅ |
| Quản lý chiến dịch Newsletter & retry email lỗi | ❌ | ❌ | ✅ |
| Thay đổi Site Settings & Navigation | ❌ | ❌ | ✅ |

---

## 3. Danh mục 79 Use Cases nguyên tử theo 16 nhóm chức năng

### Nhóm 01: Public Reader & Discovery (`UC-01` → `UC-06`)
- [x] **UC-01:** Xem danh sách bài viết trang chủ (Featured + Phân trang)
- [x] **UC-02:** Xem chi tiết bài viết
- [x] **UC-03:** Xem danh sách bài viết theo Tag
- [x] **UC-04:** Xem trang hồ sơ & danh sách bài viết của Tác giả
- [x] **UC-05:** Xem chi tiết Trang tĩnh (Static Page)
- [x] **UC-06:** Tìm kiếm bài viết (Search)

### Nhóm 02: Authentication & Account (`UC-07` → `UC-17`)
- [x] **UC-07:** Đăng ký tài khoản Member (Email + Password)
- [x] **UC-08:** Xác thực Email tài khoản Member
- [x] **UC-09:** Gửi lại Email xác thực tài khoản
- [x] **UC-10:** Đăng nhập Member (Email + Password)
- [x] **UC-11:** Đăng nhập Admin (Email + Password)
- [x] **UC-12:** Đăng nhập bằng OAuth (Google / GitHub)
- [x] **UC-13:** Đăng xuất (Thu hồi phiên đăng nhập)
- [x] **UC-14:** Yêu cầu khôi phục mật khẩu (Forgot Password)
- [x] **UC-15:** Đặt lại mật khẩu mới bằng Token (Reset Password)
- [x] **UC-16:** Cập nhật hồ sơ cá nhân (Profile)
- [x] **UC-17:** Đổi mật khẩu (khi đã đăng nhập)

### Nhóm 03: Bookmarks — Reader (`UC-18` → `UC-20`)
- [x] **UC-18:** Lưu bài viết (Add Bookmark)
- [x] **UC-19:** Bỏ lưu bài viết (Remove Bookmark)
- [x] **UC-20:** Xem danh sách bài viết đã lưu (Bookmarks)

### Nhóm 04: Comments — Reader (`UC-21` → `UC-25`)
- [x] **UC-21:** Đăng bình luận mới (Comment gốc)
- [x] **UC-22:** Trả lời bình luận (Reply cấp 2)
- [x] **UC-23:** Sửa bình luận của chính mình
- [x] **UC-24:** Xóa bình luận của chính mình
- [x] **UC-25:** Báo cáo bình luận vi phạm (Report Comment)

### Nhóm 05: Newsletter — Reader (`UC-26` → `UC-29`)
- [x] **UC-26:** Gửi yêu cầu đăng ký Newsletter (Guest)
- [x] **UC-27:** Xác nhận đăng ký Newsletter qua Email (Confirm Double Opt-in)
- [x] **UC-28:** Cập nhật tùy chọn nhận Newsletter trong Profile (Member)
- [x] **UC-29:** Hủy đăng ký Newsletter 1 chạm (1-click Unsubscribe)

### Nhóm 06: Admin — Posts (`UC-30` → `UC-37b`)
- [x] **UC-30:** Xem & Lọc danh sách bài viết (Admin)
- [x] **UC-31:** Tạo bài viết mới (Draft)
- [x] **UC-32:** Chỉnh sửa & Lưu bài viết
- [x] **UC-33:** Xem trước bài viết chưa xuất bản (Preview Draft / Scheduled)
- [x] **UC-34:** Xuất bản bài viết ngay (Publish)
- [x] **UC-35:** Hẹn giờ xuất bản bài viết (Schedule)
- [x] **UC-36:** Gỡ bài viết về trạng thái nháp (Unpublish)
- [x] **UC-37:** Xóa mềm bài viết (Chuyển vào Thùng rác)
- [x] **UC-37a:** Khôi phục bài viết từ Thùng rác (Restore from Trash)
- [x] **UC-37b:** Xóa vĩnh viễn bài viết trong Thùng rác (Hard Delete)

### Nhóm 07: Admin — Post Revisions (`UC-38` → `UC-41`)
- [x] **UC-38:** Tự động tạo Revision Snapshot *(System `<<include>>` khi Save/Publish/Restore)*
- [x] **UC-39:** Xem danh sách lịch sử chỉnh sửa của bài viết
- [x] **UC-40:** Xem chi tiết nội dung một phiên bản Revision
- [x] **UC-41:** Khôi phục bài viết về phiên bản cũ (Restore Revision)

### Nhóm 08: Admin — Static Pages (`UC-42` → `UC-47b`)
- [x] **UC-42:** Xem danh sách trang tĩnh (Admin)
- [x] **UC-43:** Tạo trang tĩnh mới (Draft)
- [x] **UC-44:** Chỉnh sửa trang tĩnh
- [x] **UC-45:** Xuất bản trang tĩnh (Publish Page)
- [x] **UC-46:** Gỡ trang tĩnh về trạng thái nháp (Unpublish Page)
- [x] **UC-47:** Xóa mềm trang tĩnh (Chuyển vào Thùng rác)
- [x] **UC-47a:** Khôi phục trang tĩnh từ Thùng rác (Restore Page)
- [x] **UC-47b:** Xóa vĩnh viễn trang tĩnh trong Thùng rác (Hard Delete Page)

### Nhóm 09: Admin — Tags (`UC-48` → `UC-51`)
- [x] **UC-48:** Xem danh sách Tags (Admin)
- [x] **UC-49:** Tạo Tag mới
- [x] **UC-50:** Chỉnh sửa Tag
- [x] **UC-51:** Xóa Tag

### Nhóm 10: Admin — Media Library (`UC-52` → `UC-54`)
- [x] **UC-52:** Upload hình ảnh (Media Upload)
- [x] **UC-53:** Xem & Tìm kiếm thư viện Media
- [x] **UC-54:** Xóa tệp Media

### Nhóm 11: Admin — Site Settings (`UC-55` → `UC-56`)
- [x] **UC-55:** Cập nhật thông tin chung của Blog (General Site Settings)
- [x] **UC-56:** Quản lý Menu điều hướng (Header & Footer Navigation)

### Nhóm 12: Admin — Comment Moderation (`UC-57` → `UC-62`)
- [x] **UC-57:** Xem danh sách bình luận (Admin)
- [x] **UC-58:** Xem danh sách báo cáo vi phạm (Reported Comments)
- [x] **UC-59:** Ẩn bình luận (Hide Comment)
- [x] **UC-60:** Khôi phục bình luận đã ẩn (Unhide Comment)
- [x] **UC-61:** Xóa bình luận (Admin Delete Comment)
- [x] **UC-62:** Đánh dấu đã xử lý báo cáo vi phạm (Resolve Report)

### Nhóm 13: Admin — Member Management (`UC-63` → `UC-65`)
- [x] **UC-63:** Xem & Lọc danh sách Members
- [x] **UC-64:** Khóa tài khoản Member (Suspend)
- [x] **UC-65:** Mở khóa tài khoản Member (Unsuspend)

### Nhóm 14: Admin — Newsletter Management (`UC-66` → `UC-68`)
- [x] **UC-66:** Xem & Lọc danh sách Subscribers
- [x] **UC-67:** Xem danh sách & chi tiết chiến dịch Newsletter
- [x] **UC-68:** Gửi lại các email thất bại trong chiến dịch (Retry Failed)

### Nhóm 15: Admin — Analytics (`UC-69`)
- [x] **UC-69:** Xem Dashboard thống kê lượt đọc & tổng quan (Basic Analytics)

### Nhóm 16: System & Background Workers (`UC-70` → `UC-75`)
- [x] **UC-70:** Ghi nhận lượt xem bài viết (Track Post View — chống spam F5/bot)
- [x] **UC-71:** Tự động xuất bản bài viết khi đến giờ hẹn (Scheduled Publisher Worker)
- [x] **UC-72:** Gửi email Newsletter bất đồng bộ theo batch (Newsletter Worker)
- [x] **UC-73:** Xuất Sitemap động (`sitemap.xml`)
- [x] **UC-74:** Xuất cấu hình thu thập dữ liệu (`robots.txt`)
- [x] **UC-75:** Xuất RSS Feed động (`rss.xml`)

---

## 4. Đặc tả chi tiết từng Use Case

### Nhóm 01: Public Reader & Discovery

#### UC-01: Xem danh sách bài viết trang chủ (Featured + Phân trang)
- **Actors:** Guest, Member (và Admin khi xem trang công khai)
- **Tiền điều kiện:** Không yêu cầu đăng nhập; hệ thống hoạt động bình thường.
- **Đầu vào:** Query `page` (mặc định `1`, số nguyên ≥ 1), `limit` (mặc định `12`, giới hạn tối đa `50`).
- **Luồng chính:**
  1. Độc giả truy cập trang chủ `/` (hoặc `/?page=N`).
  2. Tại `page = 1`, hệ thống lấy tối đa **3 bài viết nổi bật mới nhất** (`status = published`, `deleted_at IS NULL`, `is_featured = true`, sắp xếp `published_at DESC`) để hiển thị ở cụm **Featured** đầu trang (kiểu Ghost Source).
  3. Hệ thống lấy danh sách bài viết mới nhất đã xuất bản (`published_at DESC`) theo trang (`limit = 12`), **loại trừ các bài đã hiển thị trong cụm Featured ở trang 1** để tránh trùng lặp.
  4. Mỗi thẻ bài viết hiển thị: ảnh bìa (`feature_image`), tiêu đề, tóm tắt (`excerpt`), Primary Tag, tên & avatar tác giả, ngày xuất bản (`published_at`) và thời gian đọc (`reading_time_minutes`).
  5. Hiển thị thanh phân trang dạng trang số (`1, 2, 3...`, Previous/Next) kèm metadata tổng số trang (`total_pages`, `total_items`) để tối ưu SEO.
- **Luồng ngoại lệ:**
  - *Chưa có bài viết nào được xuất bản:* Hiển thị trạng thái rỗng (Empty State) thân thiện, không báo lỗi.
  - *Không có bài `is_featured = true`:* Ẩn cụm Featured và hiển thị thẳng danh sách bài mới nhất từ đầu trang.
  - *`page` không hợp lệ (`<= 0`, không phải số) hoặc vượt quá `total_pages`:* Chuẩn hóa về `page = 1` hoặc trả danh sách rỗng kèm link quay lại trang 1.
- **Hậu điều kiện:** Trang chủ render nhanh (ưu tiên cache/SSR), tuyệt đối không lộ bài `draft` hay `scheduled`.

#### UC-02: Xem chi tiết bài viết
- **Actors:** Guest, Member (và Admin khi xem trang công khai)
- **Tiền điều kiện:** Bài viết tồn tại với `status = published` và `deleted_at IS NULL`.
- **Đầu vào:** Path param `slug` (truy cập qua route `/posts/:slug`).
- **Luồng chính:**
  1. Độc giả truy cập `/posts/:slug`.
  2. Hệ thống truy vấn bài viết theo `slug` (kèm thông tin tác giả và danh sách Tags).
  3. Hệ thống trả về trang chi tiết đầy đủ: tiêu đề, tóm tắt (`excerpt`), ảnh bìa (`feature_image` + `alt`), tên/avatar/bio ngắn tác giả, `published_at`, `reading_time_minutes`, danh sách Tags, nội dung HTML đã sanitize và **Mục lục tự động (Table of Contents)** trích từ các heading `H2`/`H3` (nếu bài có ≥ 2 heading).
  4. Render đầy đủ thẻ SEO: `<title>` (`meta_title` fallback `title`), `<meta name="description">`, `canonical_url`, Open Graph, Twitter Card và JSON-LD `BlogPosting`.
  5. Hiển thị tối đa **3 bài viết liên quan** cùng Primary Tag (loại trừ bài hiện tại, sắp xếp mới nhất trước; nếu không đủ 3 bài cùng Tag thì chỉ hiển thị số bài có hoặc ẩn cụm nếu 0 bài).
  6. Nếu là `Member` đang đăng nhập, hiển thị đúng trạng thái nút Bookmark (`is_bookmarked = true/false`).
  7. Tải khu vực bình luận (`UC-21`/`UC-22`) và gửi tín hiệu bất đồng bộ sang `UC-70` (Ghi nhận lượt xem) mà không chặn luồng render/cache trang bài viết.
- **Luồng ngoại lệ:**
  - *Slug không tồn tại, đã xóa mềm, hoặc đang ở trạng thái `draft`/`scheduled`:* Trả về `404 Not Found` (tuyệt đối không lộ thông tin bài chưa xuất bản).
  - *Bài viết không có heading `H2`/`H3`:* Ẩn khối Mục lục tự động (TOC).
- **Hậu điều kiện:** Trang bài viết hiển thị chuẩn SEO, tốc độ cao; lượt xem hợp lệ được ghi nhận bất đồng bộ.

#### UC-03: Xem danh sách bài viết theo Tag
- **Actors:** Guest, Member (và Admin khi xem trang công khai)
- **Tiền điều kiện:** Không yêu cầu đăng nhập.
- **Đầu vào:** Route `/tags` (trang tổng hợp) hoặc `/tags/:slug?page=1&limit=12`.
- **Luồng chính:**
  1. Khi truy cập `/tags`, hệ thống hiển thị danh sách tất cả Tags đang có **≥ 1 bài viết `published`**, kèm tên, mô tả ngắn và số lượng bài viết thuộc mỗi Tag.
  2. Khi truy cập `/tags/:slug`, hệ thống truy vấn thông tin Tag (tên, mô tả, ảnh bìa, SEO meta) và danh sách bài viết có `status = published`, `deleted_at IS NULL` gắn Tag đó (bao gồm cả Primary Tag và Secondary Tag), sắp xếp `published_at DESC` và phân trang (`limit = 12`).
  3. Render thẻ SEO riêng của Tag (`meta_title`, `meta_description`, Open Graph, Canonical URL).
- **Luồng ngoại lệ:**
  - *Tag `slug` không tồn tại:* Trả về `404 Not Found`.
  - *Tag tồn tại nhưng chưa có bài viết `published` nào:* Trả về `200 OK` hiển thị Empty State thân thiện và gắn thẻ `<meta name="robots" content="noindex">` để tránh Google index trang nội dung mỏng (thin content).
  - *`page` không hợp lệ:* Chuẩn hóa về `page = 1` tương tự `UC-01`.
- **Hậu điều kiện:** Độc giả duyệt được bài viết theo chủ đề nhanh chóng và tối ưu SEO.

#### UC-04: Xem trang hồ sơ & danh sách bài viết của Tác giả
- **Actors:** Guest, Member (và Admin khi xem trang công khai)
- **Tiền điều kiện:** Không yêu cầu đăng nhập; tài khoản tác giả tồn tại với `role = admin` và trạng thái hoạt động.
- **Đầu vào:** Path param `slug` qua route `/authors/:slug?page=1&limit=12`.
- **Luồng chính:**
  1. Độc giả truy cập `/authors/:slug`.
  2. Hệ thống xác minh tồn tại user có `slug` khớp và `role = admin`.
  3. Hiển thị thông tin công khai của tác giả: ảnh đại diện (`avatar`), tên hiển thị (`display_name`), tiểu sử (`bio`), liên kết mạng xã hội (Website, GitHub, LinkedIn, X/Twitter...), và tổng số bài viết đã xuất bản (tuyệt đối không trả về `email` cá nhân hay thông tin nhạy cảm).
  4. Hiển thị danh sách các bài viết `status = published`, `deleted_at IS NULL` của tác giả đó, sắp xếp `published_at DESC`, phân trang (`limit = 12`).
  5. Render thẻ SEO & JSON-LD `Person`.
- **Luồng ngoại lệ:**
  - *Slug không tồn tại hoặc thuộc tài khoản `member`:* Trả về `404 Not Found` (bảo vệ quyền riêng tư độc giả).
  - *Tác giả chưa có bài viết `published` nào:* Hiển thị thông tin hồ sơ kèm Empty State (gắn `noindex`).
- **Hậu điều kiện:** Hồ sơ tác giả và danh mục bài viết hiển thị chính xác, an toàn quyền riêng tư.

#### UC-05: Xem chi tiết Trang tĩnh (Static Page)
- **Actors:** Guest, Member (và Admin khi xem trang công khai)
- **Tiền điều kiện:** Trang tĩnh tồn tại với `status = published` và `deleted_at IS NULL`.
- **Đầu vào:** Path param `slug` ở cấp root (`/:slug`, ví dụ: `/about`, `/projects`, `/contact`, `/privacy`).
- **Luồng chính:**
  1. Độc giả truy cập `/:slug` (sau khi router đã kiểm tra không trùng các route hệ thống cố định như `/posts`, `/tags`, `/authors`, `/admin`, `/api`, `/search`, `/account`, `/bookmarks`, `/auth`, `/sitemap.xml`, `/rss.xml`, `/robots.txt`).
  2. Hệ thống truy vấn trang tĩnh có `slug` khớp, `status = published` và `deleted_at IS NULL`.
  3. Hiển thị tiêu đề trang, ảnh bìa (tùy chọn) và nội dung HTML đã sanitize (không hiển thị thông tin tác giả, ngày xuất bản, bookmark hay khu vực bình luận).
  4. Render thẻ SEO riêng (`meta_title`, `meta_description`, Open Graph, Canonical URL, JSON-LD `WebPage`).
- **Luồng ngoại lệ:**
  - *Slug không tồn tại, đã xóa mềm hoặc đang ở trạng thái `draft`:* Trả về `404 Not Found`.
- **Hậu điều kiện:** Trang tĩnh hiển thị gọn gàng, sạch sẽ và chuẩn SEO.

#### UC-06: Tìm kiếm bài viết (Search)
- **Actors:** Guest, Member (và Admin khi xem trang công khai)
- **Tiền điều kiện:** Không yêu cầu đăng nhập.
- **Đầu vào:** Từ khóa `q` (trim khoảng trắng, độ dài `2–100` ký tự); tùy chọn `page` & `limit` khi ở trang `/search?q=...`.
- **Luồng chính:**
  1. Độc giả mở hộp tìm kiếm nhanh (Search Overlay kiểu Ghost Sodo Search bằng icon Search hoặc phím tắt `Cmd/Ctrl + K`) và nhập từ khóa (debounce ~300ms).
  2. Hệ thống chuẩn hóa từ khóa (hỗ trợ tiếng Việt có dấu và không dấu qua `unaccent`, chống ký tự đặc biệt gây lỗi truy vấn) và chỉ truy vấn các bài viết `status = published`, `deleted_at IS NULL` cùng các Tag đang có ≥ 1 bài `published`.
  3. Xếp hạng kết quả theo trọng số độ liên quan: **Tiêu đề > Tag / Excerpt > Nội dung thuần**.
  4. Trong Search Overlay trả về 2 nhóm:
     - **Bài viết:** tối đa 10 kết quả nhanh (tiêu đề, đoạn trích highlight từ khóa khớp, ngày đăng, primary tag).
     - **Tags:** tối đa 5 Tag khớp tên/slug.
  5. Khi người dùng nhấn `Enter` hoặc chọn **"Xem tất cả kết quả"**, chuyển sang trang `/search?q=...` hiển thị đầy đủ kết quả bài viết có phân trang (`limit = 12`, gắn `<meta name="robots" content="noindex">`).
- **Luồng ngoại lệ:**
  - *`q` rỗng hoặc < 2 ký tự:* Không gọi tìm kiếm toàn văn; hiển thị gợi ý các Tag phổ biến.
  - *Không tìm thấy kết quả nào:* Hiển thị trạng thái không có kết quả kèm gợi ý đổi từ khóa hoặc duyệt theo Tag.
  - *Gọi API tìm kiếm quá dày (spam/scrape):* Áp dụng Rate Limit (`429 Too Many Requests`).
- **Hậu điều kiện:** Độc giả tìm thấy bài viết/chủ đề liên quan nhanh chóng; không lộ bài `draft`/`scheduled`.

---

### Nhóm 02: Authentication & Account

#### UC-07: Đăng ký tài khoản Member (Email + Password)
- **Actor:** Guest (chưa đăng nhập)
- **Tiền điều kiện:** Chưa có phiên đăng nhập hiện tại; địa chỉ email chưa được sử dụng.
- **Đầu vào:** `display_name` (2–60 ký tự), `email` (định dạng hợp lệ, chuẩn hóa chữ thường & trim), `password` (≥ 8 ký tự, chứa ít nhất 1 chữ cái và 1 chữ số), tùy chọn `subscribe_newsletter` (boolean, mặc định `false`).
- **Luồng chính:**
  1. Guest điền form đăng ký và gửi yêu cầu.
  2. Backend kiểm tra Rate Limit theo IP, validate các trường đầu vào và kiểm tra tính duy nhất của `email`.
  3. Băm mật khẩu bằng thuật toán an toàn (Argon2id hoặc bcrypt cost ≥ 12).
  4. Tạo bản ghi tài khoản mới với `role = member`, `status = active`, `email_verified = false` (tuyệt đối không cho phép client truyền trường `role`).
  5. Tạo mã xác thực email dùng 1 lần (lưu hash của token trong DB, hết hạn sau **24 giờ**) và đẩy job gửi email xác thực vào hàng đợi bất đồng bộ.
  6. Cấp phiên đăng nhập ngay cho Member mới; giao diện hiển thị banner nhắc xác thực email (dùng được Bookmarks & Profile ngay, nhưng quyền Bình luận và trạng thái Newsletter chỉ kích hoạt sau khi xác thực email).
- **Luồng ngoại lệ:**
  - *Email đã tồn tại:* Trả về `409 Conflict` kèm thông báo gợi ý đăng nhập hoặc quên mật khẩu.
  - *Dữ liệu không hợp lệ (email sai định dạng, mật khẩu yếu):* Trả `400 Bad Request` kèm chi tiết lỗi từng trường.
  - *Gửi đăng ký liên tục (spam/bot):* Chặn bởi Rate Limiter (`429 Too Many Requests`).
- **Hậu điều kiện:** Tài khoản Member mới được tạo an toàn, phiên đăng nhập được thiết lập và email xác thực đang được gửi đi.

#### UC-08: Xác thực Email tài khoản Member
- **Actors:** Member (hoặc Guest khi mở link trên thiết bị khác)
- **Tiền điều kiện:** Tài khoản tồn tại với `email_verified = false` và có mã xác thực hợp lệ.
- **Đầu vào:** `token` xác thực một lần (từ liên kết `/auth/verify-email?token=...`).
- **Luồng chính:**
  1. Người dùng bấm liên kết xác thực trong email (không yêu cầu phải đang đăng nhập trên cùng trình duyệt).
  2. Backend băm `token` nhận được và đối chiếu với bản ghi token chưa sử dụng (`used_at IS NULL`) và còn hạn (`expires_at > NOW()`).
  3. Trong cùng một transaction: cập nhật tài khoản `email_verified = true`, `email_verified_at = NOW()`, đánh dấu `used_at = NOW()` cho token.
  4. Nếu lúc đăng ký người dùng có chọn nhận Newsletter (`pending`), tự động chuyển bản ghi subscriber tương ứng sang `subscribed`.
  5. Không tự động cấp session mới (tránh rủi ro session fixation); hiển thị thông báo xác thực thành công kèm nút quay về trang chủ (nếu đã đăng nhập) hoặc nút Đăng nhập.
- **Luồng ngoại lệ:**
  - *Token không tồn tại, sai hoặc đã được sử dụng:* Trả `400 Bad Request` (nếu email đã xác thực từ trước thì thông báo thân thiện *"Email đã được xác thực"*).
  - *Token đã hết hạn (> 24 giờ):* Trả `410 Gone` / `400` kèm nút gọi `UC-09` (Gửi lại Email xác thực).
  - *Tài khoản đã bị khóa (`suspended`):* Từ chối kích hoạt (`403 Forbidden`).
- **Hậu điều kiện:** Tài khoản được đánh dấu đã xác thực email và mở khóa đầy đủ quyền Bình luận & Newsletter.

#### UC-09: Gửi lại Email xác thực tài khoản
- **Actor:** Member (đang đăng nhập)
- **Tiền điều kiện:** Member đã đăng nhập, tài khoản có `status = active` và `email_verified = false`.
- **Đầu vào:** Phiên đăng nhập hiện tại (không cần nhập lại email).
- **Luồng chính:**
  1. Member bấm nút **"Gửi lại email xác thực"** trên banner thông báo hoặc trang Profile.
  2. Backend kiểm tra trạng thái `email_verified = false` và kiểm tra ngưỡng chống spam (**cooldown 60 giây** kể từ lần gửi gần nhất và **tối đa 5 lần/giờ** cho mỗi tài khoản).
  3. Vô hiệu hóa toàn bộ token xác thực cũ chưa dùng của tài khoản này.
  4. Tạo token xác thực mới (hạn 24 giờ, lưu hash trong DB) và đẩy job gửi email bất đồng bộ vào hàng đợi.
  5. Trả về `202 Accepted` kèm thời gian cooldown còn lại (60s) để Frontend đếm ngược nút bấm.
- **Luồng ngoại lệ:**
  - *Email đã được xác thực từ trước:* Trả `409 Conflict` / `400` thông báo tài khoản đã xác thực.
  - *Bấm gửi lại trong thời gian cooldown hoặc vượt quá 5 lần/giờ:* Trả `429 Too Many Requests` kèm `Retry-After`.
  - *Tài khoản bị khóa (`suspended`):* Trả `403 Forbidden`.
- **Hậu điều kiện:** Token xác thực cũ bị hủy, email xác thực mới được đẩy vào hàng đợi gửi đi an toàn.

#### UC-10: Đăng nhập Member (Email + Password)
- **Actor:** Guest (đăng nhập vào tài khoản Member hoặc Admin dùng với tư cách người đọc)
- **Tiền điều kiện:** Người dùng đã có tài khoản với mật khẩu hợp lệ và trạng thái `status = active`.
- **Đầu vào:** `email` (chuẩn hóa chữ thường & trim), `password`, `remember_me` (boolean, mặc định `true`).
- **Luồng chính:**
  1. Người dùng nhập email, mật khẩu trên form đăng nhập công khai (`/auth/login` hoặc modal Portal) và gửi yêu cầu.
  2. Backend kiểm tra Rate Limit chống brute-force (tối đa **5 lần thất bại / 15 phút** theo cặp IP + email).
  3. Tìm tài khoản theo `email`, kiểm tra mật khẩu bằng constant-time verify (`Argon2id` / `bcrypt`).
  4. Kiểm tra `status = active`; tạo phiên đăng nhập mới (Access Token ngắn hạn + Refresh Token rotation lưu hash trong bảng `sessions`, hạn **24 giờ** nếu `remember_me = false` hoặc **30 ngày** nếu `remember_me = true`), ghi nhận `last_login_at`, `ip_address`, `user_agent`.
  5. Trả về thông tin cơ bản của người dùng và điều hướng về trang trước đó (chỉ chấp nhận relative path để chống Open Redirect).
- **Luồng ngoại lệ:**
  - *Sai email, sai mật khẩu, hoặc tài khoản tạo qua OAuth chưa đặt mật khẩu:* Trả `401 Unauthorized` với thông báo chung *"Email hoặc mật khẩu không đúng"* (không tiết lộ tài khoản có tồn tại hay không).
  - *Tài khoản bị khóa (`suspended`):* Trả `403 Forbidden`.
  - *Vượt ngưỡng đăng nhập sai:* Trả `429 Too Many Requests` kèm thời gian chờ.
- **Hậu điều kiện:** Phiên đăng nhập hợp lệ được thiết lập (hỗ trợ cả tài khoản `admin` đăng nhập tại cổng Public để đọc/bình luận thuận tiện).

#### UC-11: Đăng nhập Admin (Email + Password)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Tài khoản Admin đã được khởi tạo sẵn (qua CLI/Seed hoặc Admin hiện tại) với `role = admin` và `status = active`.
- **Đầu vào:** `email` (chuẩn hóa chữ thường & trim), `password` tại trang `/admin/login`.
- **Luồng chính:**
  1. Admin nhập email và mật khẩu tại `/admin/login` và gửi yêu cầu.
  2. Backend kiểm tra Rate Limit chống brute-force (**tối đa 5 lần thất bại / 15 phút** theo cặp IP + email).
  3. Tìm tài khoản theo `email`, xác thực mật khẩu (constant-time) và kiểm tra `role = admin`, `status = active`.
  4. Tạo phiên đăng nhập Admin (Access Token ngắn hạn + Refresh Token rotation, thời hạn tối đa **7 ngày**), ghi nhận **Audit Log** (`admin_login_success`, IP, User-Agent, timestamp).
  5. Điều hướng vào trang chủ Admin Dashboard (`/admin`).
- **Luồng ngoại lệ:**
  - *Sai email, sai mật khẩu, hoặc tài khoản không phải `role = admin`:* Ghi Audit Log (`admin_login_failed`) và trả `401 Unauthorized` với thông báo chung *"Thông tin đăng nhập không hợp lệ"* (tránh tiết lộ email có phải Admin hay không).
  - *Vượt ngưỡng đăng nhập sai:* Trả `429 Too Many Requests` kèm thời gian chờ.
- **Hậu điều kiện:** Phiên quản trị hợp lệ được thiết lập và lưu vết kiểm toán đầy đủ. *(Lưu ý: Schema tài khoản dự phòng sẵn trường cho 2FA/TOTP ở Phase 2+).*

#### UC-12: Đăng nhập bằng OAuth (Google / GitHub)
- **Actor:** Guest (đăng ký mới hoặc đăng nhập vào tài khoản Member)
- **Tiền điều kiện:** OAuth Provider (Google / GitHub) đã được cấu hình hợp lệ; người dùng đồng ý cấp quyền `openid/email/profile` (hoặc `read:user user:email` với GitHub).
- **Đầu vào:** `provider` (`google` | `github`), OAuth callback `code` và `state`.
- **Luồng chính:**
  1. Người dùng bấm **"Tiếp tục với Google / GitHub"** → Backend tạo `state` + `PKCE code_verifier` (lưu tạm có TTL ngắn) và chuyển hướng sang trang ủy quyền của provider.
  2. Tại callback, Backend đối chiếu `state` (chống CSRF), đổi `code` + `code_verifier` lấy profile và **primary verified email** (với GitHub gọi thêm `/user/emails` nếu cần).
  3. Kiểm tra cặp `(provider, provider_account_id)` trong bảng `oauth_accounts`:
     - **Đã tồn tại:** Lấy user liên kết, kiểm tra `status = active` và cấp phiên đăng nhập.
     - **Chưa tồn tại, nhưng trùng email một `Member` đã `email_verified = true`:** Tự động tạo liên kết trong `oauth_accounts` và cấp phiên đăng nhập.
     - **Chưa tồn tại và chưa có user nào trùng email:** Tạo mới `Member` (`role = member`, `status = active`, `email_verified = true`, `password_hash = NULL`, tên & avatar lấy từ provider), lưu `oauth_accounts` và cấp phiên đăng nhập (30 ngày).
  4. Chuyển hướng về trang trước đó (chỉ chấp nhận relative path).
- **Luồng ngoại lệ:**
  - *Sai/hết hạn `state` hoặc người dùng bấm Hủy tại provider:* Chuyển về trang đăng nhập kèm thông báo thân thiện.
  - *Provider không trả về email đã xác thực:* Từ chối (`400`) và yêu cầu xác thực email tại Google/GitHub trước.
  - *Email trùng với tài khoản `Admin` hoặc `Member` chưa xác thực (`email_verified = false`):* Từ chối tự động liên kết (`409 Conflict`, hướng dẫn đăng nhập bằng Email + Password) để chống chiếm quyền tài khoản (account takeover).
  - *Tài khoản đã bị khóa (`suspended`):* Từ chối (`403 Forbidden`).
- **Hậu điều kiện:** Người dùng được đăng nhập an toàn với đúng `role = member`.

#### UC-13: Đăng xuất (Thu hồi phiên đăng nhập)
- **Actors:** Member, Admin
- **Tiền điều kiện:** Người dùng đang có phiên đăng nhập (hoặc còn auth cookie tại trình duyệt).
- **Đầu vào:** Phiên đăng nhập hiện tại; tùy chọn phạm vi `all_devices` (mặc định `false` — thiết bị hiện tại; `true` khi bấm *"Đăng xuất khỏi tất cả thiết bị"* trong trang bảo mật tài khoản).
- **Luồng chính:**
  1. Người dùng bấm **Đăng xuất** (hoặc **Đăng xuất tất cả thiết bị**).
  2. Backend xác định `session_id` (hoặc `user_id` nếu `all_devices = true`) và cập nhật `revoked_at = NOW()` cho phiên tương ứng trong DB (và đưa Access Token còn hạn vào denylist ngắn hạn trên Redis nếu dùng JWT stateless).
  3. Xóa sạch auth cookies phía trình duyệt (`Set-Cookie` hết hạn).
  4. Trả về `204 No Content` và chuyển hướng về trang chủ (với Member) hoặc `/admin/login` (với Admin).
- **Luồng ngoại lệ:**
  - *Phiên/Refresh Token đã hết hạn hoặc bị thu hồi từ trước:* Vẫn xóa sạch cookie phía trình duyệt và trả thành công (idempotent) để không kẹt người dùng.
- **Hậu điều kiện:** Refresh Token bị vô hiệu hóa hoàn toàn, không thể dùng lại để xin cấp Access Token mới.

#### UC-14: Yêu cầu khôi phục mật khẩu (Forgot Password)
- **Actor:** Guest (Member hoặc Admin quên mật khẩu)
- **Tiền điều kiện:** Không yêu cầu đăng nhập.
- **Đầu vào:** `email` (định dạng hợp lệ, chuẩn hóa chữ thường & trim).
- **Luồng chính:**
  1. Người dùng nhập email tại `/auth/forgot-password` và gửi yêu cầu.
  2. Backend kiểm tra Rate Limit theo IP và validate định dạng email.
  3. Nếu tồn tại tài khoản khớp `email` với `status = active` (áp dụng cho cả `Member`, tài khoản OAuth-only muốn đặt thêm mật khẩu, và `Admin`) và không vi phạm cooldown (**60 giây/lần**, **tối đa 5 lần/giờ**):
     - Vô hiệu hóa toàn bộ token đặt lại mật khẩu cũ chưa dùng.
     - Tạo token dùng 1 lần (lưu hash trong DB, hết hạn sau **30 phút**).
     - Đẩy job gửi email chứa liên kết đặt lại mật khẩu (`/auth/reset-password?token=...`).
     - Nếu tài khoản thuộc `role = admin`, ghi **Audit Log** (`admin_password_reset_requested`, IP, User-Agent) và gắn thông báo cảnh báo bảo mật trong email.
  4. Luôn trả về `202 Accepted` với thông báo chung (*"Nếu email tồn tại trong hệ thống, liên kết đặt lại mật khẩu đã được gửi"*) để chống dò email (anti-enumeration).
- **Luồng ngoại lệ:**
  - *Email sai định dạng:* Trả `400 Bad Request`.
  - *Vượt ngưỡng Rate Limit theo IP:* Trả `429 Too Many Requests`.
  - *Email không tồn tại hoặc tài khoản `suspended`:* Không gửi email nhưng vẫn trả `202 Accepted` với thông báo chung.
- **Hậu điều kiện:** Token đặt lại mật khẩu có thời hạn ngắn được phát hành an toàn cho tài khoản hợp lệ.

#### UC-15: Đặt lại mật khẩu mới bằng Token (Reset Password)
- **Actor:** Guest (Member hoặc Admin có token đặt lại mật khẩu hợp lệ)
- **Tiền điều kiện:** Token đặt lại mật khẩu tồn tại, chưa sử dụng và chưa hết hạn (≤ 30 phút); tài khoản có `status = active`.
- **Đầu vào:** `token`, `new_password` (≥ 8 ký tự, chứa ít nhất 1 chữ cái và 1 chữ số).
- **Luồng chính:**
  1. Người dùng mở liên kết `/auth/reset-password?token=...`, nhập mật khẩu mới và gửi yêu cầu.
  2. Backend kiểm tra Rate Limit, validate độ mạnh của `new_password`, băm `token` để tra cứu bản ghi hợp lệ (`used_at IS NULL`, `expires_at > NOW()`).
  3. Trong cùng một transaction:
     - Cập nhật `password_hash` mới (Argon2id/bcrypt).
     - Đánh dấu `used_at = NOW()` cho token reset.
     - Nếu `email_verified = false`, tự động cập nhật `email_verified = true`, `email_verified_at = NOW()` (người dùng đã chứng minh quyền sở hữu hộp thư).
     - Thu hồi **toàn bộ phiên đăng nhập cũ** (`sessions.revoked_at = NOW()`) của tài khoản trên mọi thiết bị.
  4. Đẩy job gửi email thông báo *"Mật khẩu tài khoản vừa được thay đổi"*; nếu là `Admin`, ghi thêm **Audit Log** (`admin_password_reset_completed`).
  5. Không tự cấp phiên mới; chuyển hướng người dùng về trang Đăng nhập tương ứng (`/auth/login` hoặc `/admin/login`) kèm thông báo thành công.
- **Luồng ngoại lệ:**
  - *Token sai, đã sử dụng hoặc hết hạn (> 30 phút):* Trả `400 Bad Request` kèm link quay lại `UC-14` để yêu cầu link mới.
  - *Mật khẩu mới không đạt yêu cầu:* Trả `400 Bad Request` kèm chi tiết lỗi.
  - *Tài khoản đã bị khóa (`suspended`):* Từ chối (`403 Forbidden`).
- **Hậu điều kiện:** Mật khẩu mới có hiệu lực, toàn bộ phiên cũ bị thu hồi và token bị vô hiệu hóa vĩnh viễn.

#### UC-16: Cập nhật hồ sơ cá nhân (Profile)
- **Actors:** Member, Admin
- **Tiền điều kiện:** Người dùng đã đăng nhập với trạng thái `status = active`.
- **Đầu vào:**
  - *Chung (Member & Admin):* `display_name` (2–60 ký tự), `bio` (tối đa 300 ký tự, plain text), tùy chọn upload `avatar` (JPEG/PNG/WebP/AVIF, tối đa 2MB).
  - *Riêng Admin (Tác giả):* `slug` (ASCII kebab-case, unique, không trùng reserved slugs), `social_links` (`website`, `github`, `linkedin`, `x` — validate định dạng `https://`).
  - *Không cho sửa:* `email` (chỉ đọc ở v1.0), `role`, `status`.
- **Luồng chính:**
  1. Người dùng mở trang cài đặt tài khoản (`/account` với Member hoặc `/admin/profile` với Admin), chỉnh sửa thông tin và bấm **Lưu**.
  2. Backend validate độ dài, định dạng URL và loại bỏ mã độc/HTML trong `display_name`/`bio`.
  3. Nếu có tải lên `avatar` mới: kiểm tra kích thước ≤ 2MB, xác thực **magic bytes**, resize ảnh vuông gọn nhẹ (VD: 256×256 WebP), lưu lên Object Storage và xóa ảnh avatar cũ (nếu thuộc storage hệ thống).
  4. Cập nhật bản ghi người dùng; nếu là `Admin`, xóa cache trang hồ sơ tác giả `/authors/:slug` và các bài viết liên quan.
- **Luồng ngoại lệ:**
  - *Dữ liệu không hợp lệ (tên quá ngắn, URL sai giao thức, file avatar giả mạo hoặc > 2MB):* Trả `400 Bad Request` / `413 Payload Too Large`.
  - *`slug` tác giả của Admin bị trùng:* Trả `409 Conflict`.
- **Hậu điều kiện:** Hồ sơ cá nhân được cập nhật đồng bộ trên giao diện đọc bài, bình luận và trang tác giả.

#### UC-17: Đổi mật khẩu (khi đã đăng nhập)
- **Actors:** Member, Admin
- **Tiền điều kiện:** Người dùng đã đăng nhập với `status = active`.
- **Đầu vào:** `current_password` (bắt buộc nếu tài khoản đã có `password_hash`; bỏ qua nếu tài khoản OAuth-only đang đặt mật khẩu lần đầu), `new_password` (≥ 8 ký tự, chứa ít nhất 1 chữ cái và 1 chữ số).
- **Luồng chính:**
  1. Người dùng gửi yêu cầu đổi/đặt mật khẩu trong trang bảo mật tài khoản.
  2. Backend kiểm tra Rate Limit và validate độ mạnh của `new_password`.
  3. Nếu tài khoản đã có `password_hash`: xác thực `current_password` và kiểm tra `new_password` không trùng mật khẩu cũ.
  4. Trong cùng một transaction:
     - Cập nhật `password_hash` mới (Argon2id/bcrypt).
     - Thu hồi toàn bộ phiên ở các thiết bị khác (`sessions.revoked_at = NOW()` với `id != current_session_id`).
     - Rotate Refresh Token cho phiên hiện tại để giữ người dùng không bị văng ra đột ngột.
  5. Đẩy job gửi email thông báo *"Mật khẩu tài khoản vừa được thay đổi"*; nếu là `Admin`, ghi thêm **Audit Log** (`admin_password_changed`).
- **Luồng ngoại lệ:**
  - *`current_password` không đúng:* Trả `400 Bad Request` / `401` (tính vào bộ đếm Rate Limit).
  - *`new_password` trùng mật khẩu cũ hoặc không đạt yêu cầu độ mạnh:* Trả `400 Bad Request`.
  - *Vượt ngưỡng Rate Limit:* Trả `429 Too Many Requests`.
- **Hậu điều kiện:** Mật khẩu mới có hiệu lực, các thiết bị khác bị đăng xuất hoàn toàn, phiên hiện tại được cấp token mới an toàn.

---

### Nhóm 03: Bookmarks — Reader

#### UC-18: Lưu bài viết (Add Bookmark)
- **Actors:** Member, Admin (đã đăng nhập)
- **Tiền điều kiện:** Người dùng đã đăng nhập với `status = active` (không bắt buộc `email_verified = true`).
- **Đầu vào:** `post_id` của bài viết cần lưu.
- **Luồng chính:**
  1. Người dùng bấm nút **Bookmark** trên thẻ bài viết hoặc trang chi tiết `/posts/:slug`.
  2. Backend kiểm tra Rate Limit và xác minh bài viết tồn tại với `status = published`, `deleted_at IS NULL`.
  3. Kiểm tra ngưỡng chống spam (tối đa **500 bookmarks/tài khoản**).
  4. Thực hiện lưu vào bảng `bookmarks` với khóa duy nhất `(user_id, post_id)` theo cơ chế **idempotent** (`ON CONFLICT DO NOTHING`): nếu mới tạo trả `201 Created`, nếu đã lưu từ trước trả `200 OK` và giữ nguyên `created_at` ban đầu.
- **Luồng ngoại lệ:**
  - *Chưa đăng nhập (`Guest`):* Trả `401 Unauthorized` (Frontend mở modal đăng nhập).
  - *Bài viết không tồn tại, đã xóa mềm hoặc đang `draft`/`scheduled`:* Trả `404 Not Found`.
  - *Vượt giới hạn 500 bookmarks:* Trả `422 Unprocessable Entity` thông báo đạt giới hạn lưu trữ.
- **Hậu điều kiện:** Bài viết được gắn dấu đã lưu (`is_bookmarked = true`) và xuất hiện trong danh sách Bookmarks cá nhân.

#### UC-19: Bỏ lưu bài viết (Remove Bookmark)
- **Actors:** Member, Admin (đã đăng nhập)
- **Tiền điều kiện:** Người dùng đã đăng nhập với `status = active`.
- **Đầu vào:** `post_id` của bài viết cần bỏ lưu.
- **Luồng chính:**
  1. Người dùng bấm nút **Bỏ lưu (Remove Bookmark)** trên trang bài viết hoặc ngay trong trang danh sách Bookmarks.
  2. Backend thực hiện xóa cứng bản ghi khớp `(current_user_id, post_id)` trong bảng `bookmarks` (cho phép bỏ lưu cả khi bài viết đã bị gỡ về Draft/xóa mềm).
  3. Trả về `204 No Content` theo cơ chế **idempotent** (xóa thành công hay bản ghi vốn không tồn tại đều trả `204`).
- **Luồng ngoại lệ:**
  - *Chưa đăng nhập (`Guest`):* Trả `401 Unauthorized`.
- **Hậu điều kiện:** Bản ghi Bookmark không còn tồn tại; trạng thái nút Bookmark chuyển về `is_bookmarked = false`.

#### UC-20: Xem danh sách bài viết đã lưu (Bookmarks)
- **Actors:** Member, Admin (đã đăng nhập)
- **Tiền điều kiện:** Người dùng đã đăng nhập với `status = active`.
- **Đầu vào:** Query `page` (mặc định `1`), `limit` (mặc định `12`, tối đa `50`) tại route `/bookmarks`.
- **Luồng chính:**
  1. Người dùng truy cập trang `/bookmarks`.
  2. Backend truy vấn các bản ghi `bookmarks` thuộc `current_user_id` nối với bảng `posts`, chỉ lọc các bài có `status = published` và `deleted_at IS NULL`.
  3. Sắp xếp theo thời điểm lưu mới nhất (`bookmarks.created_at DESC`) và phân trang (`limit = 12`).
  4. Hiển thị thẻ bài viết (ảnh bìa, tiêu đề, excerpt, Primary Tag, `reading_time_minutes`, thời điểm đã lưu) kèm nút Bỏ lưu nhanh (`UC-19`).
- **Luồng ngoại lệ:**
  - *Chưa đăng nhập (`Guest`):* Trả `401 Unauthorized` / chuyển hướng sang trang đăng nhập.
  - *Chưa có bài viết nào được lưu:* Hiển thị Empty State thân thiện kèm nút khám phá trang chủ.
- **Hậu điều kiện:** Người dùng quản lý và mở đọc lại danh sách bài viết yêu thích dễ dàng, không lộ bài đã gỡ.

---

### Nhóm 04: Comments — Reader

#### UC-21: Đăng bình luận mới (Comment gốc)
- **Actors:** Member (đã xác thực email), Admin
- **Tiền điều kiện:** Người dùng đã đăng nhập, `status = active`, `email_verified = true`; bài viết tồn tại với `status = published` và `deleted_at IS NULL`.
- **Đầu vào:** `post_id`, `content` (trim khoảng trắng, độ dài `1–2000` ký tự, hỗ trợ Markdown cơ bản an toàn).
- **Luồng chính:**
  1. Người dùng nhập bình luận dưới bài viết và bấm **Gửi bình luận**.
  2. Backend kiểm tra quyền (`email_verified = true`), kiểm tra Rate Limit chống spam (**tối đa 5 bình luận / 5 phút / tài khoản** — áp dụng cho Member) và xác minh bài viết `published`.
  3. Validate độ dài `content`, lưu nguyên văn Markdown (`content_raw`) và render sẵn HTML an toàn (`content_html`) chỉ cho phép subset an toàn (**bold, italic, inline code, code block, link** tự gắn `rel="nofollow noopener noreferrer"`), loại bỏ hoàn toàn thẻ HTML thô, script và ảnh.
  4. Tạo bản ghi bình luận mới với `parent_id = NULL`, `status = visible` (Post-moderation), `is_edited = false`.
  5. Trả về `201 Created` kèm dữ liệu bình luận để hiển thị ngay lập tức dưới bài viết (Admin bình luận có gắn huy hiệu *Author/Admin*).
- **Luồng ngoại lệ:**
  - *Chưa đăng nhập:* Trả `401 Unauthorized`.
  - *Member chưa xác thực email:* Trả `403 Forbidden` kèm nút gửi lại email xác thực (`UC-09`).
  - *Tài khoản `suspended`:* Trả `403 Forbidden`.
  - *Nội dung rỗng hoặc > 2000 ký tự:* Trả `400 Bad Request`.
  - *Gửi quá nhanh (spam):* Trả `429 Too Many Requests`.
- **Hậu điều kiện:** Bình luận gốc mới được lưu an toàn và hiển thị công khai ngay dưới bài viết.

#### UC-22: Trả lời bình luận (Reply cấp 2)
- **Actors:** Member (đã xác thực email), Admin
- **Tiền điều kiện:** Người dùng đã đăng nhập, `status = active`, `email_verified = true`; bài viết ở trạng thái `published`; bình luận được trả lời tồn tại, thuộc đúng `post_id` và đang ở trạng thái `visible`.
- **Đầu vào:** `post_id`, `target_comment_id` (bình luận đang được bấm Reply), `content` (`1–2000` ký tự, Markdown an toàn).
- **Luồng chính:**
  1. Người dùng bấm **Trả lời (Reply)** dưới một bình luận gốc hoặc một bình luận cấp 2, nhập nội dung và gửi.
  2. Backend kiểm tra quyền (`email_verified = true`), Rate Limit (dùng chung ngân sách **5 bình luận / 5 phút** với `UC-21`), validate và sanitize Markdown tương tự `UC-21`.
  3. Chuẩn hóa phân cấp 2 tầng:
     - Nếu `target_comment` là bình luận gốc (`parent_id IS NULL`): gán `parent_id = target_comment.id`, `reply_to_user_id = target_comment.user_id`.
     - Nếu `target_comment` đã là bình luận cấp 2 (`parent_id IS NOT NULL`): gán `parent_id = target_comment.parent_id` và `reply_to_user_id = target_comment.user_id` để giao diện hiển thị nhãn `@Tên` giữ rõ mạch hội thoại.
  4. Lưu bình luận mới với `status = visible` và trả về `201 Created` (không gửi email thông báo reply ở v1.0 để tiết kiệm quota email).
- **Luồng ngoại lệ:**
  - *`target_comment` không tồn tại, không thuộc `post_id`, đã bị ẩn (`hidden`) hoặc đã xóa:* Trả `404 Not Found` / `409 Conflict`.
  - *Các lỗi quyền, xác thực email, validate độ dài và Rate Limit:* Xử lý tương tự `UC-21`.
- **Hậu điều kiện:** Bình luận trả lời được gắn đúng phân cấp tối đa 2 tầng và hiển thị ngay dưới bình luận gốc.

#### UC-23: Sửa bình luận của chính mình
- **Actors:** Member, Admin (đối với bình luận thuộc quyền sở hữu của mình)
- **Tiền điều kiện:** Người dùng đã đăng nhập (`status = active`), là tác giả bình luận (`comment.user_id == current_user_id`), bình luận đang ở trạng thái `visible` và chưa xóa. Với `Member`, thời điểm sửa phải nằm trong vòng **15 phút** kể từ `created_at` (`Admin` không bị giới hạn thời gian).
- **Đầu vào:** `comment_id`, `content` (`1–2000` ký tự, Markdown an toàn).
- **Luồng chính:**
  1. Người dùng bấm **Sửa** trên bình luận của mình, cập nhật nội dung và bấm **Lưu**.
  2. Backend kiểm tra quyền sở hữu, trạng thái `visible` và khung thời gian 15 phút (với `Member`).
  3. Validate độ dài `content`, tạo lại `content_html` đã sanitize theo bộ quy tắc Markdown an toàn của `UC-21`.
  4. Cập nhật `content_raw`, `content_html`, đặt `is_edited = true`, `edited_at = NOW()`.
  5. Trả về `200 OK` kèm dữ liệu bình luận đã cập nhật (UI hiển thị nhãn *"Đã chỉnh sửa"*).
- **Luồng ngoại lệ:**
  - *Không phải chủ sở hữu bình luận:* Trả `403 Forbidden`.
  - *Bình luận đã bị Admin ẩn (`hidden`) hoặc đã xóa:* Trả `409 Conflict` / `404 Not Found`.
  - *Member sửa quá hạn 15 phút:* Trả `403 Forbidden` thông báo đã hết thời gian chỉnh sửa.
  - *Nội dung rỗng hoặc > 2000 ký tự:* Trả `400 Bad Request`.
- **Hậu điều kiện:** Nội dung bình luận mới được lưu an toàn và gắn dấu đã chỉnh sửa.

#### UC-24: Xóa bình luận của chính mình
- **Actors:** Member, Admin (đối với bình luận thuộc quyền sở hữu của mình)
- **Tiền điều kiện:** Người dùng đã đăng nhập (`status = active`), là tác giả bình luận (`comment.user_id == current_user_id`), bình luận chưa bị xóa trước đó (không giới hạn thời gian xóa).
- **Đầu vào:** `comment_id` (kèm xác nhận trên giao diện).
- **Luồng chính:**
  1. Người dùng bấm **Xóa** trên bình luận của chính mình và xác nhận.
  2. Backend kiểm tra quyền sở hữu và đánh dấu xóa mềm (`status = deleted`, `deleted_at = NOW()`, `deleted_by = current_user_id`).
  3. Quy tắc hiển thị công khai sau khi xóa:
     - Public API tuyệt đối **không trả về** `content_raw`, `content_html` hay thông tin tác giả cũ (dữ liệu gốc chỉ lưu nội bộ trong DB phục vụ tra cứu/kiểm toán của Admin nếu cần).
     - Nếu là reply cấp 2 hoặc bình luận gốc **không có** reply con `visible` → ẩn hoàn toàn khỏi danh sách bình luận công khai.
     - Nếu là bình luận gốc **đang có** ≥ 1 reply con `visible` → trả về node placeholder *"Bình luận đã bị xóa"* để giữ nguyên mạch hội thoại bên dưới.
  4. Trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *Không phải chủ sở hữu bình luận:* Trả `403 Forbidden`.
  - *Bình luận không tồn tại hoặc đã bị xóa từ trước:* Trả `404 Not Found` (hoặc idempotent `204`).
- **Hậu điều kiện:** Bình luận biến mất khỏi giao diện công khai (hoặc chuyển thành placeholder nếu có reply con) mà vẫn đảm bảo dấu vết kiểm toán.

#### UC-25: Báo cáo bình luận vi phạm (Report Comment)
- **Actor:** Member (đã xác thực email)
- **Tiền điều kiện:** Member đã đăng nhập, `status = active`, `email_verified = true`; bình luận mục tiêu tồn tại, đang ở trạng thái `visible` và không thuộc về chính người báo cáo.
- **Đầu vào:** `comment_id`, `reason` (`spam` | `harassment` | `hate_speech` | `off_topic` | `other`), `note` (tùy chọn, tối đa 500 ký tự, plain text).
- **Luồng chính:**
  1. Member bấm **Báo cáo (Report)** trên một bình luận, chọn lý do, nhập ghi chú (nếu có) và gửi.
  2. Backend kiểm tra quyền (`email_verified = true`), Rate Limit (**tối đa 10 báo cáo / giờ / tài khoản**), xác minh bình luận đang `visible` và `comment.user_id != current_user_id`.
  3. Tạo bản ghi trong bảng `comment_reports` với `status = open` và ràng buộc duy nhất `(comment_id, reporter_id)`.
  4. Không tự động ẩn bình luận (tránh bị lạm dụng report tập thể); bình luận được đưa vào hàng đợi kiểm duyệt của Admin (`UC-58` / `UC-59`).
  5. Trả về `201 Created` kèm thông báo cảm ơn đã báo cáo.
- **Luồng ngoại lệ:**
  - *Tự báo cáo bình luận của chính mình:* Trả `400 Bad Request`.
  - *Đã báo cáo bình luận này trước đó:* Trả `409 Conflict` thông báo *"Bạn đã báo cáo bình luận này trước đó"*.
  - *Bình luận không tồn tại hoặc đã bị ẩn/xóa:* Trả `404 Not Found`.
  - *Member chưa xác thực email hoặc vượt Rate Limit:* Trả `403` / `429`.
- **Hậu điều kiện:** Báo cáo vi phạm được lưu an toàn và hiển thị trong hàng đợi kiểm duyệt của Admin.

---

### Nhóm 05: Newsletter — Reader

#### UC-26: Gửi yêu cầu đăng ký Newsletter (Guest)
- **Actor:** Guest
- **Tiền điều kiện:** Không yêu cầu đăng nhập.
- **Đầu vào:** `email` (định dạng hợp lệ, chuẩn hóa chữ thường & trim), trường ẩn `honeypot` chống bot tự động.
- **Luồng chính:**
  1. Guest nhập email vào form đăng ký Newsletter (cuối bài viết / footer / modal) và bấm **Đăng ký**.
  2. Backend kiểm tra `honeypot` (nếu có giá trị → âm thầm bỏ qua và trả `202`), kiểm tra Rate Limit theo IP và validate định dạng email.
  3. Kiểm tra bản ghi trong `newsletter_subscribers` theo `email`:
     - **Chưa tồn tại:** Tạo mới với `status = pending`, tạo `unsubscribe_token` bí mật riêng cho subscriber.
     - **Đang là `pending` hoặc `unsubscribed`:** Nếu không vi phạm cooldown **60 giây/email**, giữ/chuyển về `pending`.
     - **Đã là `subscribed`:** Không gửi thêm email mới (tránh spam).
  4. Với trường hợp cần xác nhận (`pending`), vô hiệu hóa token xác nhận cũ (nếu có), sinh token Double Opt-in mới (hạn **24 giờ**, lưu hash) và đẩy job gửi email xác nhận vào Queue.
  5. Luôn trả về `202 Accepted` với thông báo chung (*"Vui lòng kiểm tra hộp thư để xác nhận đăng ký"*) để chống dò danh sách subscriber.
- **Luồng ngoại lệ:**
  - *Email sai định dạng:* Trả `400 Bad Request`.
  - *Vượt Rate Limit theo IP:* Trả `429 Too Many Requests`.
- **Hậu điều kiện:** Yêu cầu đăng ký Newsletter ở trạng thái `pending` chờ xác nhận qua `UC-27`; tuyệt đối không lộ thông tin email đã đăng ký trước đó.

#### UC-27: Xác nhận đăng ký Newsletter qua Email (Confirm Double Opt-in)
- **Actor:** Guest
- **Tiền điều kiện:** Bản ghi subscriber tồn tại ở trạng thái `pending` và có token xác nhận hợp lệ.
- **Đầu vào:** `token` từ liên kết `/newsletter/confirm?token=...`.
- **Luồng chính:**
  1. Độc giả mở email xác nhận và bấm liên kết Double Opt-in.
  2. Backend băm `token`, kiểm tra bản ghi token tồn tại, `used_at IS NULL` và `expires_at > NOW()`.
  3. Trong cùng transaction: cập nhật `newsletter_subscribers.status = subscribed`, `subscribed_at = NOW()`, và đánh dấu `used_at = NOW()` cho token.
  4. Hiển thị trang xác nhận đăng ký thành công kèm nút quay về trang chủ (không gửi Welcome Email ở v1.0 để tiết kiệm quota email).
- **Luồng ngoại lệ:**
  - *Token sai, không tồn tại hoặc đã sử dụng:* Nếu email đã `subscribed` thì hiển thị thông báo thân thiện *"Bạn đã đăng ký nhận bản tin rồi"*; ngược lại trả `400 Bad Request`.
  - *Token đã hết hạn (> 24 giờ):* Trả `410 Gone` / `400` kèm hướng dẫn nhập lại email tại form đăng ký (`UC-26`).
- **Hậu điều kiện:** Địa chỉ email chính thức nằm trong danh sách nhận bản tin `subscribed`.

#### UC-28: Cập nhật tùy chọn nhận Newsletter trong Profile (Member)
- **Actors:** Member, Admin (đã đăng nhập)
- **Tiền điều kiện:** Người dùng đã đăng nhập với `status = active`. Để **Bật** nhận Newsletter bắt buộc `email_verified = true` (để **Tắt** không yêu cầu).
- **Đầu vào:** `subscribed` (boolean: `true` | `false`).
- **Luồng chính:**
  1. Người dùng bật hoặc tắt công tắc **Nhận bản tin bài viết mới (Newsletter)** trong trang Profile.
  2. Backend dùng bảng `newsletter_subscribers` làm nguồn chân lý duy nhất (khóa theo `email`, tự động liên kết `user_id` nếu email này từng đăng ký dạng Guest trước đó):
     - Nếu `subscribed = true`: kiểm tra `email_verified = true`, upsert bản ghi với `status = subscribed`, `subscribed_at = NOW()` (bỏ qua bước double opt-in vì email đã được xác thực).
     - Nếu `subscribed = false`: cập nhật bản ghi sang `status = unsubscribed`, `unsubscribed_at = NOW()`.
  3. Trả về `200 OK` kèm trạng thái mới nhất.
- **Luồng ngoại lệ:**
  - *Member chưa xác thực email nhưng cố bật `subscribed = true`:* Trả `403 Forbidden` kèm hướng dẫn xác thực email (`UC-09`).
- **Hậu điều kiện:** Trạng thái nhận bản tin của Member được đồng bộ tức thì và nhất quán trong `newsletter_subscribers`.

#### UC-29: Hủy đăng ký Newsletter 1 chạm (1-click Unsubscribe)
- **Actors:** Guest, Member (không yêu cầu đăng nhập)
- **Tiền điều kiện:** Email newsletter gửi đi có đính kèm `unsubscribe_token` bí mật hợp lệ và header chuẩn RFC 8058.
- **Đầu vào:** `unsubscribe_token` qua 1 trong 2 kênh:
  1. `POST /api/v1/content/newsletter/unsubscribe` (kích hoạt trực tiếp bởi nút **Unsubscribe** 1 chạm của Gmail / Apple Mail / Yahoo theo chuẩn `List-Unsubscribe-Post: List-Unsubscribe=One-Click`).
  2. Liên kết cuối email `/newsletter/unsubscribe?token=...` mở trang web gọn có nút bấm gửi `POST` xác nhận (tránh các trình quét link bảo mật của doanh nghiệp tự gọi `GET` làm hủy nhầm).
- **Luồng chính:**
  1. Độc giả bấm nút Unsubscribe 1 chạm trên trình duyệt email hoặc bấm nút xác nhận trên trang hủy đăng ký.
  2. Backend xác thực `unsubscribe_token` và tìm bản ghi tương ứng trong `newsletter_subscribers`.
  3. Cập nhật `status = unsubscribed`, `unsubscribed_at = NOW()` theo cơ chế **idempotent** (nếu đã hủy từ trước vẫn trả thành công).
  4. Tự động đồng bộ trạng thái trên trang Profile nếu subscriber liên kết với một tài khoản `Member`.
- **Luồng ngoại lệ:**
  - *`unsubscribe_token` không hợp lệ hoặc bị sửa đổi:* Trả `400 Bad Request`.
- **Hậu điều kiện:** Địa chỉ email bị loại khỏi danh sách nhận bản tin tức thì, đảm bảo tuân thủ chuẩn chống spam của Gmail/Yahoo.

---

### Nhóm 06: Admin — Posts

#### UC-30: Xem & Lọc danh sách bài viết (Admin)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ vào Admin Dashboard.
- **Đầu vào:** Query `status` (`all` | `draft` | `scheduled` | `published` | `trash`, mặc định `all` loại trừ `trash`), `tag_id` / `tag_slug`, `is_featured`, `q` (tìm theo tiêu đề), `sort` (`updated_at_desc` mặc định | `published_at_desc` | `views_desc`), `page` (mặc định `1`), `limit` (mặc định `20`, tối đa `100`).
- **Luồng chính:**
  1. Admin mở màn hình `/admin/posts` và áp dụng các bộ lọc/từ khóa/sắp xếp (giao diện tương tự Ghost Admin).
  2. Backend truy vấn danh sách bài viết khớp điều kiện:
     - Khi `status = trash`: chỉ trả về các bài có `deleted_at IS NOT NULL` (phục vụ xem lại/khôi phục khi xóa nhầm).
     - Các trạng thái khác: chỉ trả về các bài có `deleted_at IS NULL`.
  3. Trả về danh sách kèm metadata phân trang và số lượng bài theo từng tab trạng thái (All, Draft, Scheduled, Published, Trash); mỗi bản ghi gồm: tiêu đề, slug, ảnh bìa nhỏ, trạng thái, Primary Tag, tác giả, thời điểm cập nhật/xuất bản/hẹn giờ, tổng lượt xem và cờ đã gửi Newsletter.
- **Luồng ngoại lệ:**
  - *Không phải `role = admin`:* Trả `403 Forbidden`.
  - *Không có bài viết nào khớp bộ lọc:* Trả danh sách rỗng kèm nút tạo bài viết mới (`UC-31`).
- **Hậu điều kiện:** Admin nắm bắt và lọc nhanh toàn bộ kho bài viết kể cả thùng rác.

#### UC-31: Tạo bài viết mới (Draft)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** `title` (mặc định `"Untitled"` nếu bỏ trống khi tạo nhanh kiểu Ghost), tùy chọn `slug`, `excerpt`, `content_json`, `feature_image`, `tag_ids`, SEO meta.
- **Luồng chính:**
  1. Admin bấm **New Post** → Frontend mở ngay màn hình Editor trống (chưa gọi API cho đến khi có thao tác nhập liệu đầu tiên hoặc bấm Save, tránh tạo bản nháp rác khi bấm nhầm).
  2. Backend nhận yêu cầu tạo bài mới, tự động sinh `slug` chuẩn ASCII kebab-case từ tiêu đề tiếng Việt không dấu (nếu trùng với bài viết đang tồn tại sẽ tự gắn hậu tố `-2`, `-3`... hoặc trả `409` nếu Admin cố tình nhập slug thủ công bị trùng).
  3. Sanitize nội dung HTML render sẵn, trích xuất `content_plaintext` phục vụ Full-Text Search, tính `reading_time_minutes` (tối thiểu 1 phút).
  4. Tạo bản ghi bài viết với `status = draft`, `author_id = current_admin_id`, liên kết `posts_tags` (theo đúng thứ tự để xác định Primary Tag) và kích hoạt `<<include>>` `UC-38` tạo Revision đầu tiên.
  5. Trả về `201 Created` kèm `post_id` và `version` để Editor chuyển sang chế độ chỉnh sửa (`UC-32`).
- **Luồng ngoại lệ:**
  - *Slug nhập tay sai định dạng hoặc trùng với bài viết khác:* Trả `400` / `409 Conflict`.
  - *`tag_ids` chứa ID không tồn tại:* Trả `400 Bad Request`.
- **Hậu điều kiện:** Bài viết mới được lưu an toàn ở trạng thái `draft` (không lộ ra Public Blog).

#### UC-32: Chỉnh sửa & Lưu bài viết
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại và chưa bị xóa mềm (`deleted_at IS NULL`).
- **Đầu vào:** `post_id`, các trường cập nhật (`title`, `slug`, `excerpt`, `content_json`, `feature_image`, `feature_image_alt`, `tag_ids` theo thứ tự để xác định Primary Tag, `is_featured`, SEO meta), `save_trigger` (`autosave` | `manual`), và `expected_version` (Optimistic Locking).
- **Luồng chính:**
  1. **Với bài `draft`:** Editor tự động gọi **Autosave** sau 3–5 giây ngừng gõ hoặc khi Admin bấm `Ctrl/Cmd + S` / nút Save.
  2. **Với bài `published` / `scheduled`:** Không autosave trực tiếp lên bản công khai; chỉ cập nhật khi Admin chủ động bấm **Update** (tránh lộ câu chữ đang viết dở).
  3. Backend kiểm tra `expected_version` khớp `posts.version` hiện tại; validate dữ liệu, kiểm tra tính duy nhất của `slug` (nếu có đổi).
  4. Render & sanitize `content_html`, trích xuất `content_plaintext` (phục vụ Search), tính lại `reading_time_minutes`, đồng bộ bảng `posts_tags` và tăng `version = version + 1`.
  5. Gọi `<<include>>` `UC-38` để tạo Revision Snapshot nếu tiêu đề/nội dung thay đổi (áp dụng giãn cách thời gian đối với `autosave` để không làm trôi nhanh giới hạn 25 revisions).
  6. Nếu bài đang ở trạng thái `published`: tự động xóa cache trang bài viết (cả slug cũ lẫn slug mới nếu đổi slug), trang chủ, các trang Tag liên quan, Sitemap và RSS.
- **Luồng ngoại lệ:**
  - *`expected_version` không khớp (mở 2 tab hoặc có Admin khác vừa lưu trước):* Trả `409 Conflict` kèm dữ liệu phiên bản mới nhất để tránh ghi đè mất nội dung.
  - *Slug mới bị trùng bài khác:* Trả `409 Conflict`.
  - *Bài viết đã ở trong thùng rác (`deleted_at IS NOT NULL`):* Trả `404` / `409`.
- **Hậu điều kiện:** Thay đổi bài viết được lưu an toàn, nhất quán phiên bản và đồng bộ cache nếu đang xuất bản.

#### UC-33: Xem trước bài viết chưa xuất bản (Preview Draft / Scheduled)
- **Actors:** Admin (Owner), và người nhận liên kết Preview bí mật (nếu Admin chia sẻ)
- **Tiền điều kiện:** Bài viết tồn tại và chưa xóa mềm (`deleted_at IS NULL`).
- **Đầu vào:** `post_id` (khi xem trực tiếp trong phiên Admin tại `/admin/posts/:id/preview`) hoặc `preview_token` (UUID ngẫu nhiên bảo mật qua `/preview/:preview_token`).
- **Luồng chính:**
  1. Admin bấm nút **Preview** trên Editor để xem ngay trong phiên đăng nhập, hoặc bật/copy **Link xem trước bí mật** (có nút tạo lại/thu hồi `preview_token` bất kỳ lúc nào).
  2. Backend xác thực phiên Admin hoặc đối chiếu `preview_token` hợp lệ của bài viết.
  3. Render bài viết bằng đúng layout trang đọc bài Public (`UC-02`, kèm TOC), gắn thanh banner *"Chế độ xem trước — Bài viết chưa được xuất bản"*.
  4. Thiết lập nghiêm ngặt `<meta name="robots" content="noindex, nofollow">` và `Cache-Control: private, no-store`; **không** kích hoạt `UC-70` (đếm lượt xem) và tắt khu vực bình luận/bookmark.
  5. Nếu bài viết đã được xuất bản (`status = published`), truy cập `/preview/:preview_token` sẽ tự động chuyển hướng (`302`) sang URL công khai `/posts/:slug`.
- **Luồng ngoại lệ:**
  - *`preview_token` sai, đã bị thu hồi hoặc bài viết đã xóa mềm:* Trả `404 Not Found`.
  - *Truy cập `/admin/posts/:id/preview` khi không phải Admin:* Trả `401` / `403`.
- **Hậu điều kiện:** Admin và người được chia sẻ kiểm tra giao diện bài viết chính xác mà không làm lộ bài ra công khai hay công cụ tìm kiếm.

#### UC-34: Xuất bản bài viết ngay (Publish)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại (`deleted_at IS NULL`) ở trạng thái `draft` hoặc `scheduled`; có đủ `title`, `slug` hợp lệ và nội dung không rỗng.
- **Đầu vào:** `post_id`, tùy chọn `send_newsletter` (boolean, mặc định `false`), tùy chọn `published_at` (ISO-8601 UTC; nếu bỏ trống thì dùng `published_at` cũ nếu từng xuất bản trước đó, ngược lại dùng `NOW()`).
- **Luồng chính:**
  1. Admin mở hộp thoại **Publish** trong Editor, kiểm tra lại tùy chọn gửi Newsletter (mặc định tắt) và bấm **Xuất bản ngay**.
  2. Backend kiểm tra điều kiện xuất bản (`title` & nội dung không rỗng, `slug` duy nhất).
  3. Trong cùng một transaction:
     - Cập nhật `status = published`, `scheduled_at = NULL`, `published_at` theo quy tắc trên (giữ nguyên `published_at` cũ khi xuất bản lại bài từng gỡ để không vỡ thứ tự/SEO trừ khi Admin chủ động đổi), tăng `version`.
     - Gọi `<<include>>` `UC-38` lưu Revision loại `publish`.
     - Nếu `send_newsletter = true` và bài viết **chưa từng** có chiến dịch Newsletter (`unique(post_id)`): tạo bản ghi `newsletter_campaign` ở trạng thái `queued`.
  4. Sau khi commit: xóa cache trang chủ, trang bài viết, các Tag liên quan, trang Tác giả, Sitemap và RSS; nếu có `newsletter_campaign` mới thì đẩy job vào Queue cho `UC-72`.
  5. Trả về `200 OK` kèm URL công khai `/posts/:slug`.
- **Luồng ngoại lệ:**
  - *Bài viết thiếu tiêu đề hoặc nội dung rỗng:* Trả `400 Bad Request`.
  - *Bài viết vốn đã ở trạng thái `published`:* Trả `409 Conflict` (dùng `UC-32` để Update).
  - *Tick `send_newsletter = true` nhưng bài này đã từng gửi Newsletter trước đó:* Bỏ qua tạo chiến dịch mới và trả cảnh báo rõ ràng (chống gửi trùng).
- **Hậu điều kiện:** Bài viết chính thức hiển thị công khai chuẩn SEO và kích hoạt gửi Newsletter bất đồng bộ (nếu chọn).

#### UC-35: Hẹn giờ xuất bản bài viết (Schedule)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại (`deleted_at IS NULL`) ở trạng thái `draft` hoặc `scheduled` (cho phép cập nhật lại giờ hẹn); có đủ `title`, `slug` hợp lệ và nội dung không rỗng.
- **Đầu vào:** `post_id`, `scheduled_at` (ISO-8601, lưu UTC; UI hiển thị theo timezone của Site Settings), `send_newsletter_on_publish` (boolean, mặc định `false`).
- **Luồng chính:**
  1. Admin mở hộp thoại **Publish**, chọn chế độ **Hẹn giờ (Schedule)**, chọn ngày/giờ và tùy chọn gửi Newsletter rồi xác nhận.
  2. Backend kiểm tra điều kiện xuất bản và xác minh `scheduled_at >= NOW() + 5 phút` (tránh xung đột với chu kỳ quét của Scheduler Worker).
  3. Cập nhật `status = scheduled`, `scheduled_at`, `send_newsletter_on_publish`, tăng `version`.
  4. Cho phép Admin thay đổi lại `scheduled_at` (gọi lại `UC-35`) hoặc hủy lịch về Draft (`UC-36`) bất kỳ lúc nào trước khi `UC-71` xuất bản bài.
  5. Trả về `200 OK` kèm thời gian hẹn xuất bản.
- **Luồng ngoại lệ:**
  - *`scheduled_at` nằm trong quá khứ hoặc < 5 phút tới:* Trả `400 Bad Request`.
  - *Bài viết thiếu tiêu đề/nội dung hoặc đã ở trạng thái `published`:* Trả `400` / `409 Conflict`.
- **Hậu điều kiện:** Bài viết ở trạng thái `scheduled` (vẫn ẩn hoàn toàn khỏi Public Blog, Search, Sitemap, RSS) chờ `UC-71` tự động xuất bản đúng hạn.

#### UC-36: Gỡ bài viết về trạng thái nháp (Unpublish)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại (`deleted_at IS NULL`) và đang ở trạng thái `published` hoặc `scheduled`.
- **Đầu vào:** `post_id`.
- **Luồng chính:**
  1. Admin chọn **Gỡ về nháp (Unpublish)** hoặc **Hủy lịch hẹn (Unschedule)** trên bài viết và xác nhận.
  2. Backend chuyển `status = draft`, đặt `scheduled_at = NULL`, `send_newsletter_on_publish = false`, giữ nguyên `published_at` cũ (phục vụ xuất bản lại theo `UC-34`), tăng `version`.
  3. Giữ nguyên toàn bộ Comments, Bookmarks và dữ liệu lượt xem trong DB (chỉ tự động ẩn khỏi Public/Bookmarks/Search khi bài đang `draft`).
  4. Xóa ngay cache công khai (trang bài viết `/posts/:slug`, trang chủ, trang Tag liên quan, trang Tác giả, Sitemap, RSS).
  5. Trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Bài viết vốn đang ở trạng thái `draft`:* Trả `409 Conflict` (hoặc idempotent `200 OK`).
  - *Bài viết không tồn tại hoặc đã xóa mềm:* Trả `404 Not Found`.
- **Hậu điều kiện:** Bài viết bị ẩn tức thì khỏi Public Blog (`/posts/:slug` trả `404`), không mất dữ liệu tương tác đã có.

#### UC-37: Xóa mềm bài viết (Chuyển vào Thùng rác)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại với `deleted_at IS NULL`.
- **Đầu vào:** `post_id` (kèm hộp thoại xác nhận).
- **Luồng chính:**
  1. Admin bấm **Chuyển vào Thùng rác (Delete)** trên bài viết và xác nhận.
  2. Backend đặt `deleted_at = NOW()`, chuyển `status = draft`, `scheduled_at = NULL`, `send_newsletter_on_publish = false`.
  3. Nhờ partial unique index trên `slug` (`WHERE deleted_at IS NULL`), `slug` cũ được giải phóng ngay để có thể dùng cho bài viết mới nếu cần.
  4. Xóa ngay cache công khai (trang bài viết, trang chủ, tags, tác giả, sitemap, RSS) nếu bài trước đó đang `published`.
  5. Trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *Bài viết không tồn tại hoặc đã ở trong Thùng rác:* Trả `404 Not Found`.
- **Hậu điều kiện:** Bài viết chuyển vào Thùng rác (`status = trash` trong `UC-30`), ẩn hoàn toàn khỏi Public Blog.

#### UC-37a: Khôi phục bài viết từ Thùng rác (Restore from Trash)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại trong Thùng rác (`deleted_at IS NOT NULL`).
- **Đầu vào:** `post_id`.
- **Luồng chính:**
  1. Admin mở tab **Thùng rác** (`UC-30`) và bấm **Khôi phục (Restore)** trên bài viết.
  2. Backend kiểm tra `slug` của bài viết có bị trùng với một bài viết đang hoạt động (`deleted_at IS NULL`) hay không; nếu trùng sẽ tự động gắn hậu tố (`-restored` hoặc `-2`, `-3`...).
  3. Đặt `deleted_at = NULL`, giữ trạng thái an toàn là `status = draft` (tránh tự động hiện bài ra công khai ngoài ý muốn).
  4. Trả về `200 OK` kèm `slug` sau khôi phục.
- **Luồng ngoại lệ:**
  - *Bài viết không tồn tại hoặc không nằm trong Thùng rác:* Trả `404` / `409 Conflict`.
- **Hậu điều kiện:** Bài viết quay lại danh sách Draft để Admin kiểm tra trước khi xuất bản lại.

#### UC-37b: Xóa vĩnh viễn bài viết trong Thùng rác (Hard Delete)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết **bắt buộc đang nằm trong Thùng rác** (`deleted_at IS NOT NULL`) — không cho phép xóa cứng trực tiếp bài đang hoạt động.
- **Đầu vào:** `post_id` (kèm hộp thoại xác nhận mạnh không thể hoàn tác).
- **Luồng chính:**
  1. Admin mở tab **Thùng rác**, chọn **Xóa vĩnh viễn** và xác nhận hành động không thể hoàn tác.
  2. Backend kiểm tra `deleted_at IS NOT NULL`, sau đó xóa cứng bản ghi bài viết trong transaction (cascade xóa `post_revisions`, `posts_tags`, `bookmarks`, `comments` liên quan; giữ lại bản ghi `newsletter_campaigns` ở dạng `post_id = NULL` để bảo toàn lịch sử gửi email).
  3. Ghi **Audit Log** (`admin_post_hard_deleted`, `post_id`, tiêu đề cũ) và trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *Bài viết chưa được chuyển vào Thùng rác (`deleted_at IS NULL`):* Trả `409 Conflict` yêu cầu xóa mềm trước.
  - *Bài viết không tồn tại:* Trả `404 Not Found`.
- **Hậu điều kiện:** Bài viết bị xóa vĩnh viễn khỏi Database, giải phóng dung lượng trên VPS.

---

### Nhóm 07: Admin — Post Revisions

#### UC-38: Tự động tạo Revision Snapshot *(System `<<include>>`)*
- **Actor:** System (được kích hoạt nội bộ bởi `UC-31`, `UC-32`, `UC-34`, `UC-41`, `UC-71`)
- **Tiền điều kiện:** Một hành động tạo, lưu, xuất bản hoặc khôi phục bài viết vừa được thực thi trong transaction.
- **Đầu vào:** `post_id`, `title`, `excerpt`, `content_json`, `reason` (`create` | `autosave` | `manual_save` | `publish` | `restore`), `created_by`.
- **Luồng chính:**
  1. Hệ thống tính mã băm `content_hash = SHA-256(title + excerpt + canonical(content_json))` và so sánh với Revision mới nhất của bài viết.
  2. Nếu `content_hash` giống hệt Revision mới nhất → bỏ qua (trừ trường hợp `reason = publish` muốn đánh dấu mốc xuất bản).
  3. Nếu `reason = autosave` → chỉ tạo snapshot mới khi đã qua **≥ 10 phút** kể từ Revision gần nhất (tránh làm trôi nhanh giới hạn 25 bản trong lúc gõ bài). Các loại `create`, `manual_save`, `publish`, `restore` luôn tạo ngay nếu nội dung có thay đổi.
  4. Chèn bản ghi mới vào `post_revisions` và kiểm tra tổng số revisions của `post_id`: nếu `> 25`, tự động xóa các bản cũ nhất để giữ đúng **25 phiên bản gần nhất**.
- **Luồng ngoại lệ:**
  - *Transaction lưu bài viết chính bị rollback:* Bản ghi Revision tự động rollback theo (đảm bảo tính nguyên tử).
- **Hậu điều kiện:** Lịch sử chỉnh sửa bài viết luôn sạch sẽ, không trùng lặp và kiểm soát chặt dung lượng DB trên VPS.

#### UC-39: Xem danh sách lịch sử chỉnh sửa của bài viết
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại (`deleted_at IS NULL`).
- **Đầu vào:** `post_id`.
- **Luồng chính:**
  1. Admin mở bảng **Post History / Revisions** trong màn hình chỉnh sửa bài viết.
  2. Backend truy vấn bảng `post_revisions` theo `post_id`, sắp xếp mới nhất trước (`created_at DESC`, tối đa 25 bản).
  3. Trả về danh sách metadata nhẹ: `revision_id`, `reason` (`create` | `autosave` | `manual_save` | `publish` | `restore`), `title`, tên người thực hiện (`created_by`), `created_at` — **không trả kèm `content_json`** để tối ưu băng thông và tốc độ tải.
  4. Giao diện làm nổi bật các mốc quan trọng như `publish` và `restore`.
- **Luồng ngoại lệ:**
  - *Bài viết không tồn tại:* Trả `404 Not Found`.
- **Hậu điều kiện:** Admin nhìn thấy toàn bộ dòng thời gian chỉnh sửa bài viết để chọn bản cần xem (`UC-40`) hoặc khôi phục (`UC-41`).

#### UC-40: Xem chi tiết nội dung một phiên bản Revision
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết và bản ghi Revision tồn tại và khớp cặp `(post_id, revision_id)`.
- **Đầu vào:** `post_id`, `revision_id`.
- **Luồng chính:**
  1. Admin chọn một phiên bản trong danh sách lịch sử (`UC-39`).
  2. Backend xác minh `revision.post_id == post_id` và trả về dữ liệu đầy đủ của bản ghi (`title`, `excerpt`, `content_json`, `content_html` đã sanitize, `reason`, `created_by`, `created_at`).
  3. Giao diện hiển thị ở chế độ **xem trước chỉ đọc (Read-only Preview)** tương tự Ghost Post History kèm nút **Khôi phục phiên bản này** (`UC-41`).
- **Luồng ngoại lệ:**
  - *`revision_id` không tồn tại, không thuộc `post_id` hoặc đã bị cắt tỉa theo chính sách giữ 25 bản:* Trả `404 Not Found`.
- **Hậu điều kiện:** Admin kiểm tra được chính xác nội dung phiên bản cũ trước khi quyết định khôi phục.

#### UC-41: Khôi phục bài viết về phiên bản cũ (Restore Revision)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bài viết tồn tại (`deleted_at IS NULL`) và bản ghi `revision_id` thuộc đúng `post_id`.
- **Đầu vào:** `post_id`, `revision_id`, `expected_version` (Optimistic Locking).
- **Luồng chính:**
  1. Admin bấm **Khôi phục phiên bản này** từ màn hình xem chi tiết Revision (`UC-40`) và xác nhận (nếu bài đang `published`, hiển thị cảnh báo rõ việc cập nhật trực tiếp lên trang công khai).
  2. Backend xác minh `revision.post_id == post_id` và `expected_version`.
  3. Trong cùng một transaction:
     - Đảm bảo trạng thái hiện tại trước khi khôi phục đã có trong lịch sử (nếu chưa trùng hash thì lưu snapshot trước khi ghi đè).
     - Ghi đè `title`, `excerpt`, `content_json` từ bản ghi Revision; render lại `content_html`, `content_plaintext`, tính lại `reading_time_minutes`, tăng `version`.
     - **Giữ nguyên** `slug`, `status`, `published_at`, `tags` và SEO meta hiện tại của bài viết.
     - Gọi `<<include>>` `UC-38` tạo 1 Revision mới với `reason = restore` (giúp Admin có thể khôi phục ngược lại nếu bấm nhầm).
  4. Nếu bài đang `published`: tự động xóa cache trang bài viết và trang chủ/tags liên quan.
  5. Trả về `200 OK` kèm dữ liệu bài viết mới nhất để tải lại lên Editor.
- **Luồng ngoại lệ:**
  - *`revision_id` không tồn tại hoặc không thuộc `post_id`:* Trả `404 Not Found`.
  - *`expected_version` không khớp:* Trả `409 Conflict`.
- **Hậu điều kiện:** Bài viết khôi phục đúng nội dung cũ an toàn, không mất lịch sử và không làm gãy URL/SEO.

---

### Nhóm 08: Admin — Static Pages

#### UC-42: Xem danh sách trang tĩnh (Admin)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `status` (`all` | `draft` | `published` | `trash`, mặc định `all` loại trừ `trash`), `q` (tìm theo tiêu đề), `page` (mặc định `1`), `limit` (mặc định `20`).
- **Luồng chính:**
  1. Admin mở màn hình `/admin/pages` và chọn bộ lọc trạng thái hoặc nhập từ khóa tìm kiếm.
  2. Backend truy vấn danh sách trang tĩnh (khi `status = trash` lọc `deleted_at IS NOT NULL`, các trạng thái khác lọc `deleted_at IS NULL`), sắp xếp `updated_at DESC`.
  3. Trả về danh sách kèm số đếm theo tab trạng thái; mỗi dòng hiển thị: tiêu đề, URL công khai (`/:slug`), trạng thái badge (`Draft` / `Published` / `Trash`), `updated_at` và thao tác nhanh.
- **Luồng ngoại lệ:**
  - *Không có trang tĩnh nào:* Hiển thị Empty State kèm nút tạo trang mới (`UC-43`).
- **Hậu điều kiện:** Admin quản lý thống nhất các trang tĩnh đồng bộ trải nghiệm với màn hình Posts.

#### UC-43: Tạo trang tĩnh mới (Draft)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** `title` (mặc định `"Untitled"` giống `UC-31`), tùy chọn `slug`, `content_json`, `feature_image`, `feature_image_alt`, SEO meta.
- **Luồng chính:**
  1. Admin bấm **New Page** trong `/admin/pages` → mở chung Rich-Text Editor kiểu Ghost (tạo bản ghi khi bắt đầu nhập liệu hoặc bấm Save).
  2. Backend tự sinh `slug` ASCII kebab-case từ tiêu đề tiếng Việt không dấu; kiểm tra **không trùng danh sách reserved slugs hệ thống** (`posts`, `tags`, `authors`, `admin`, `api`, `search`, `account`, `bookmarks`, `auth`, `preview`, `newsletter`, `sitemap.xml`, `rss.xml`, `robots.txt`) và duy nhất trong nhóm trang tĩnh chưa xóa mềm.
  3. Render & sanitize `content_html`, lưu bản ghi với `type = page`, `status = draft`, `author_id = current_admin_id`.
  4. Dùng chung cơ chế Revision (`<<include>>` `UC-38`) để lưu snapshot đầu tiên.
  5. Trả về `201 Created`.
- **Luồng ngoại lệ:**
  - *Slug trùng reserved slugs hệ thống:* Trả `400 Bad Request` kèm thông báo đường dẫn được hệ thống bảo lưu.
  - *Slug trùng trang tĩnh khác đang hoạt động:* Trả `409 Conflict` (nếu nhập tay) hoặc tự thêm hậu tố `-2` (nếu sinh tự động).
- **Hậu điều kiện:** Trang tĩnh mới được tạo ở trạng thái `draft` (không lộ ra Public Blog).

#### UC-44: Chỉnh sửa trang tĩnh
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; trang tĩnh tồn tại (`type = page`, `deleted_at IS NULL`).
- **Đầu vào:** `page_id`, các trường cập nhật (`title`, `slug`, `content_json`, `feature_image`, `feature_image_alt`, SEO meta), `save_trigger` (`autosave` | `manual`), `expected_version`.
- **Luồng chính:**
  1. Áp dụng cùng quy tắc với `UC-32`: Autosave (3–5s) cho trang `draft`, chỉ cập nhật khi bấm **Update** cho trang `published`.
  2. Backend kiểm tra `expected_version` (Optimistic Locking), validate dữ liệu và kiểm tra `slug` không trùng reserved slugs hoặc trang tĩnh khác đang hoạt động.
  3. Render & sanitize `content_html`, tăng `version`, gọi `<<include>>` `UC-38` lưu Revision nếu nội dung thay đổi.
  4. Nếu trang đang `published`: xóa cache cho cả `/:old_slug` lẫn `/:new_slug` và Sitemap; nếu có đổi `slug`, UI hiển thị nhắc nhẹ Admin cập nhật lại Menu điều hướng (`UC-56`) nếu cần.
- **Luồng ngoại lệ:**
  - *`expected_version` không khớp hoặc `slug` bị trùng:* Trả `409 Conflict`.
  - *`slug` nằm trong danh sách reserved slugs:* Trả `400 Bad Request`.
- **Hậu điều kiện:** Nội dung trang tĩnh được cập nhật an toàn, đồng bộ Revisions và cache.

#### UC-45: Xuất bản trang tĩnh (Publish Page)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; trang tĩnh tồn tại (`type = page`, `deleted_at IS NULL`) ở trạng thái `draft`, có đủ `title`, `slug` hợp lệ (không trùng reserved slugs) và nội dung không rỗng.
- **Đầu vào:** `page_id`.
- **Luồng chính:**
  1. Admin bấm **Xuất bản (Publish)** trên trang tĩnh (không hỗ trợ Schedule hay Newsletter cho trang tĩnh).
  2. Backend kiểm tra điều kiện xuất bản và cập nhật `status = published`, `published_at = COALESCE(published_at, NOW())`, tăng `version`.
  3. Gọi `<<include>>` `UC-38` lưu Revision loại `publish`.
  4. Xóa cache cho route `/:slug` và `/sitemap.xml`.
  5. Trả về `200 OK` kèm URL công khai `/:slug`.
- **Luồng ngoại lệ:**
  - *Trang thiếu tiêu đề hoặc nội dung rỗng:* Trả `400 Bad Request`.
  - *Trang vốn đã `published`:* Trả `409 Conflict`.
- **Hậu điều kiện:** Trang tĩnh hiển thị công khai tại `/:slug` và xuất hiện trong `sitemap.xml` (không vào feed trang chủ hay RSS).

#### UC-46: Gỡ trang tĩnh về trạng thái nháp (Unpublish Page)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; trang tĩnh tồn tại (`type = page`, `deleted_at IS NULL`) ở trạng thái `published`.
- **Đầu vào:** `page_id`.
- **Luồng chính:**
  1. Admin chọn **Gỡ về nháp (Unpublish)** trên trang tĩnh (nếu `/:slug` đang xuất hiện trong Navigation settings, hộp thoại hiển thị cảnh báo nhẹ để Admin lưu ý kiểm tra lại Menu).
  2. Backend chuyển `status = draft`, tăng `version`.
  3. Xóa cache của route `/:slug` và `/sitemap.xml` ngay lập tức.
  4. Trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Trang tĩnh vốn đang `draft`:* Trả `409 Conflict` (hoặc idempotent `200`).
  - *Trang không tồn tại hoặc đã xóa mềm:* Trả `404 Not Found`.
- **Hậu điều kiện:** Trang tĩnh bị ẩn tức thì khỏi Public Blog (`/:slug` trả `404`).

#### UC-47: Xóa mềm trang tĩnh (Chuyển vào Thùng rác)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; trang tĩnh tồn tại (`type = page`, `deleted_at IS NULL`).
- **Đầu vào:** `page_id` (kèm hộp thoại xác nhận; hiển thị cảnh báo nhẹ nếu URL `/:slug` đang nằm trong Navigation).
- **Luồng chính:**
  1. Admin chọn **Xóa (Chuyển vào Thùng rác)** và xác nhận.
  2. Backend đặt `deleted_at = NOW()`, chuyển `status = draft`, giải phóng `slug` qua partial unique index `WHERE deleted_at IS NULL`.
  3. Xóa cache `/:slug` và `/sitemap.xml` nếu trang trước đó đang `published`.
  4. Trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *Trang tĩnh không tồn tại hoặc đã ở trong Thùng rác:* Trả `404 Not Found`.
- **Hậu điều kiện:** Trang tĩnh được chuyển vào tab Thùng rác (`UC-42`), ẩn hoàn toàn khỏi Public Blog.

#### UC-47a: Khôi phục trang tĩnh từ Thùng rác (Restore Page)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; trang tĩnh tồn tại trong Thùng rác (`type = page`, `deleted_at IS NOT NULL`).
- **Đầu vào:** `page_id`.
- **Luồng chính:**
  1. Admin mở tab **Thùng rác** trong `/admin/pages` và bấm **Khôi phục**.
  2. Backend kiểm tra `slug` có trùng trang đang hoạt động hoặc reserved slugs không; nếu trùng trang khác tự động thêm hậu tố (`-restored` / `-2`).
  3. Đặt `deleted_at = NULL`, giữ an toàn ở trạng thái `status = draft`.
  4. Trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Không tồn tại hoặc không nằm trong Thùng rác:* Trả `404` / `409 Conflict`.
- **Hậu điều kiện:** Trang tĩnh quay lại danh sách Draft để Admin kiểm tra trước khi xuất bản lại.

#### UC-47b: Xóa vĩnh viễn trang tĩnh trong Thùng rác (Hard Delete Page)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; trang tĩnh **bắt buộc đang nằm trong Thùng rác** (`deleted_at IS NOT NULL`).
- **Đầu vào:** `page_id` (kèm xác nhận không thể hoàn tác).
- **Luồng chính:**
  1. Admin bấm **Xóa vĩnh viễn** trên trang tĩnh trong Thùng rác và xác nhận.
  2. Backend xác minh `deleted_at IS NOT NULL`, xóa cứng bản ghi trang tĩnh cùng toàn bộ Revisions liên quan trong transaction.
  3. Ghi **Audit Log** (`admin_page_hard_deleted`) và trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *Trang tĩnh chưa được chuyển vào Thùng rác:* Trả `409 Conflict` yêu cầu xóa mềm trước.
- **Hậu điều kiện:** Trang tĩnh bị xóa vĩnh viễn khỏi Database.

---

### Nhóm 09: Admin — Tags

#### UC-48: Xem danh sách Tags (Admin)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `q` (tìm theo tên hoặc slug), `sort` (`name_asc` mặc định | `posts_count_desc`), `page` (mặc định `1`), `limit` (mặc định `50`, tối đa `100`).
- **Luồng chính:**
  1. Admin mở màn hình `/admin/tags` (ở v1.0 chỉ quản lý Public Tags thông thường).
  2. Backend truy vấn bảng `tags` kèm đếm số bài viết (`posts_count`, chỉ đếm bài chưa xóa mềm) gắn với mỗi Tag, lọc theo từ khóa `q` và sắp xếp theo yêu cầu.
  3. Trả về danh sách gồm: `id`, `name`, `slug`, `description`, `posts_count`, `updated_at`.
- **Luồng ngoại lệ:**
  - *Chưa có Tag nào:* Hiển thị Empty State kèm nút tạo Tag mới (`UC-49`).
- **Hậu điều kiện:** Admin nắm bắt và lọc nhanh toàn bộ danh sách chủ đề của blog.

#### UC-49: Tạo Tag mới
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** `name` (`1–60` ký tự, trim), tùy chọn `slug` (ASCII kebab-case), `description` (tối đa 500 ký tự), `feature_image`, `meta_title`, `meta_description`.
- **Luồng chính:**
  1. Admin tạo Tag đầy đủ tại `/admin/tags` **hoặc** gõ tên Tag mới và nhấn `Enter` ngay trong ô chọn Tag của Post Editor (gọi chung 1 endpoint).
  2. Backend validate `name`, tự sinh `slug` từ `name` tiếng Việt không dấu nếu bỏ trống, kiểm tra không trùng `slug` và không trùng `LOWER(name)` với Tag hiện có.
  3. Tạo bản ghi mới trong bảng `tags` và trả về `201 Created`.
- **Luồng ngoại lệ:**
  - *`name` trống/quá dài hoặc `slug` sai định dạng:* Trả `400 Bad Request`.
  - *Trùng `slug` hoặc trùng tên Tag:* Trả `409 Conflict`.
- **Hậu điều kiện:** Tag mới sẵn sàng để gắn cho bài viết và hiển thị tại `/tags/:slug` khi có ≥ 1 bài `published`.

#### UC-50: Chỉnh sửa Tag
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; Tag tồn tại.
- **Đầu vào:** `tag_id`, các trường cập nhật (`name`, `slug`, `description`, `feature_image`, `meta_title`, `meta_description`).
- **Luồng chính:**
  1. Admin mở chi tiết Tag tại `/admin/tags/:id`, chỉnh sửa thông tin và bấm **Lưu** (nếu đổi `slug` của Tag đang có ≥ 1 bài `published`, UI hiển thị cảnh báo nhẹ về ảnh hưởng SEO/link cũ).
  2. Backend validate dữ liệu và kiểm tra không trùng `slug` hoặc `LOWER(name)` với các Tag khác.
  3. Cập nhật bản ghi trong bảng `tags`.
  4. Xóa cache cho `/tags`, `/tags/:old_slug`, `/tags/:new_slug`, `/sitemap.xml` và cache danh sách bài viết liên quan.
  5. Trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Tag không tồn tại:* Trả `404 Not Found`.
  - *Trùng `slug` hoặc `LOWER(name)` với Tag khác:* Trả `409 Conflict`.
- **Hậu điều kiện:** Thông tin Tag và SEO meta mới có hiệu lực ngay trên toàn bộ blog.

#### UC-51: Xóa Tag
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; Tag tồn tại.
- **Đầu vào:** `tag_id` (kèm hộp thoại xác nhận hiển thị rõ số bài viết đang gắn Tag).
- **Luồng chính:**
  1. Admin bấm **Xóa Tag** và xác nhận sau khi xem số lượng bài viết đang gắn Tag đó.
  2. Backend thực hiện xóa cứng bản ghi trong `tags` (cascade xóa các dòng liên kết trong bảng `posts_tags`, **không** xóa bất kỳ bài viết nào).
  3. Nếu Tag bị xóa từng là Primary Tag (`position = 0`) của một bài viết, Tag có `position` nhỏ nhất tiếp theo của bài đó tự động đóng vai trò Primary Tag mới.
  4. Xóa cache cho `/tags`, `/tags/:slug`, `/sitemap.xml` và danh sách bài viết liên quan.
  5. Trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *Tag không tồn tại:* Trả `404 Not Found`.
- **Hậu điều kiện:** Tag bị xóa sạch, bài viết giữ nguyên an toàn và URL `/tags/:slug` trả `404`.

---

### Nhóm 10: Admin — Media Library

#### UC-52: Upload hình ảnh (Media Upload)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ; Object Storage đang khả dụng.
- **Đầu vào:** File ảnh `multipart/form-data` (tối đa **5MB**; định dạng hợp lệ: `JPEG`, `PNG`, `WebP`, `GIF`, `AVIF`; chặn `SVG` để chống XSS), tùy chọn `alt_text`.
- **Luồng chính:**
  1. Admin kéo-thả ảnh vào Editor, chọn ảnh bìa bài viết/tag/site hoặc bấm Upload tại Media Library.
  2. Backend kiểm tra Rate Limit, kích thước file (≤ 5MB) và đọc **magic bytes** để xác thực định dạng thực (không tin phần mở rộng hoặc `Content-Type` header).
  3. Loại bỏ toàn bộ EXIF metadata (tọa độ GPS, thông tin thiết bị) để bảo vệ riêng tư.
  4. Xử lý tối ưu ảnh gọn nhẹ cho 1 VPS:
     - Với ảnh tĩnh (`JPEG`/`PNG`/`WebP`/`AVIF`): nén & chuyển đổi sang **WebP** (chất lượng ~82%, giới hạn chiều ngang tối đa **2000px** giữ đúng tỷ lệ).
     - Với `GIF` động: giữ nguyên định dạng gốc.
     - Tạo thêm 1 bản **thumbnail 400px WebP** phục vụ hiển thị nhanh trong Media Library và card preview.
  5. Lưu tệp lên Object Storage theo đường dẫn ngẫu nhiên `YYYY/MM/<uuid>.<ext>` (cache immutable `max-age=31536000`), lưu metadata (`original_filename`, `storage_key`, `url`, `thumbnail_url`, `width`, `height`, `size_bytes`, `mime_type`, `alt_text`, `uploaded_by`) vào bảng `media_assets`.
  6. Trả về `201 Created` kèm `url`, `thumbnail_url`, `width`, `height` để Editor chèn ngay (giảm CLS cho Lighthouse).
- **Luồng ngoại lệ:**
  - *File > 5MB:* Trả `413 Payload Too Large`.
  - *File giả mạo định dạng, ảnh hỏng hoặc là SVG:* Trả `400 Bad Request`.
  - *Lỗi lưu trữ Object Storage:* Trả `503 Service Unavailable`, không tạo bản ghi rác trong DB.
- **Hậu điều kiện:** Ảnh tối ưu được lưu an toàn và sẵn sàng phục vụ qua CDN/Object Storage.

#### UC-53: Xem & Tìm kiếm thư viện Media
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `q` (tìm theo `original_filename` hoặc `alt_text`), `page` (mặc định `1`), `limit` (mặc định `24`, tối đa `60`).
- **Luồng chính:**
  1. Admin mở màn hình `/admin/media` hoặc mở **Media Picker modal** ngay trong Post/Page Editor để tái sử dụng ảnh đã upload.
  2. Backend truy vấn bảng `media_assets` (lọc theo `q` nếu có), sắp xếp mới nhất trước (`created_at DESC`) và phân trang.
  3. Trả về lưới ảnh dùng `thumbnail_url` kèm thông tin `url`, `original_filename`, `alt_text`, `width`, `height`, `size_bytes`, `created_at` cùng thao tác Copy URL, Chọn ảnh hoặc Xóa (`UC-54`).
- **Luồng ngoại lệ:**
  - *Chưa có tệp Media nào:* Hiển thị Empty State kèm vùng kéo-thả Upload (`UC-52`).
- **Hậu điều kiện:** Admin duyệt và tái sử dụng lại thư viện ảnh nhanh chóng mà không cần upload trùng.

#### UC-54: Xóa tệp Media
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bản ghi tệp Media tồn tại trong `media_assets`.
- **Đầu vào:** `media_id`, tùy chọn `force` (boolean, mặc định `false`).
- **Luồng chính:**
  1. Admin bấm **Xóa** trên một tệp trong Media Library (`UC-53`).
  2. Backend kiểm tra URL của tệp có đang được tham chiếu ở `posts.feature_image`, `tags.feature_image` hoặc `site_settings` (logo/favicon/cover) hay không.
  3. Nếu đang được tham chiếu và `force = false`: trả về `409 Conflict` kèm danh sách các mục đang dùng ảnh để UI hiện hộp thoại cảnh báo rõ ràng.
  4. Khi không có tham chiếu hoặc Admin xác nhận xóa bắt buộc (`force = true`): xóa bản ghi trong `media_assets` và xóa cả tệp chính lẫn tệp thumbnail (400px) trên Object Storage.
  5. Trả về `204 No Content`.
- **Luồng ngoại lệ:**
  - *`media_id` không tồn tại:* Trả `404 Not Found`.
  - *Lỗi kết nối Object Storage khi xóa file:* Ghi log lỗi để tác vụ dọn dẹp/retry xử lý, tránh kẹt bản ghi lỗi.
- **Hậu điều kiện:** Tệp Media bị xóa khỏi thư viện và giải phóng dung lượng lưu trữ.

---

### Nhóm 11: Admin — Site Settings

#### UC-55: Cập nhật thông tin chung của Blog (General Site Settings)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** `site_title` (`1–100` ký tự), `site_description` (tối đa 300 ký tự), `logo_url`, `favicon_url`, `cover_image_url`, `accent_color` (mã màu hex `#RRGGBB`), `timezone` (chuẩn IANA, mặc định `Asia/Ho_Chi_Minh`), `social_links` (validate `https://`), `footer_text` (tối đa 200 ký tự, plain text), `comments_enabled` (boolean, mặc định `true`). *(Không hỗ trợ Code Injection HTML/JS tự do ở v1.0 để bảo vệ chính sách CSP/XSS).*
- **Luồng chính:**
  1. Admin mở màn hình `/admin/settings`, chỉnh sửa các thông tin chung của blog và bấm **Lưu**.
  2. Backend validate toàn bộ trường đầu vào (độ dài, mã hex màu, IANA timezone hợp lệ, giao thức URL an toàn).
  3. Cập nhật bảng `site_settings`, ghi **Audit Log** (`admin_site_settings_updated`).
  4. Xóa cache `site_settings` và cache trang chủ/RSS/Sitemap liên quan.
  5. Trả về `200 OK` kèm cấu hình mới nhất.
- **Luồng ngoại lệ:**
  - *Dữ liệu sai định dạng (mã màu sai, timezone không hợp lệ, URL chứa `javascript:`):* Trả `400 Bad Request`.
- **Hậu điều kiện:** Giao diện Public Blog cập nhật đồng bộ thương hiệu, màu nhấn, múi giờ và trạng thái bình luận.

#### UC-56: Quản lý Menu điều hướng (Header & Footer Navigation)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Hai mảng 1 cấp phẳng `primary_navigation` (Header, tối đa 10 mục) và `secondary_navigation` (Footer, tối đa 12 mục); mỗi mục gồm `label` (`1–40` ký tự), `url` (đường dẫn nội bộ bắt đầu bằng `/` hoặc URL ngoài `https://...`), `open_in_new_tab` (boolean).
- **Luồng chính:**
  1. Admin mở mục **Navigation** trong `/admin/settings`, thêm/sửa/xóa hoặc kéo-thả sắp xếp thứ tự các liên kết rồi bấm **Lưu**.
  2. Backend validate độ dài mảng, độ dài `label`, và kiểm tra `url` chỉ chấp nhận relative path bắt đầu bằng `/` hoặc `https://` / `http://` (chặn tuyệt đối `javascript:`, `data:` chống XSS).
  3. Lưu cấu hình JSON vào `site_settings` và xóa cache cấu hình site.
  4. Trả về `200 OK`; giao diện Public render menu 1 cấp phẳng (link mở tab mới tự gắn `rel="noopener noreferrer"`).
- **Luồng ngoại lệ:**
  - *Vượt quá số lượng mục cho phép hoặc URL không an toàn:* Trả `400 Bad Request`.
- **Hậu điều kiện:** Thanh điều hướng Header và Footer cập nhật ngay trên toàn bộ Public Blog.

---

### Nhóm 12: Admin — Comment Moderation

#### UC-57: Xem danh sách bình luận (Admin)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `status` (`all` | `visible` | `hidden` | `deleted`, mặc định `all`), `post_id`, `user_id`, `q` (tìm theo nội dung bình luận), `page` (mặc định `1`), `limit` (mặc định `20`, tối đa `100`).
- **Luồng chính:**
  1. Admin mở màn hình `/admin/comments` và chọn bộ lọc hoặc nhập từ khóa tìm kiếm.
  2. Backend truy vấn bảng `comments` nối với thông tin tác giả và bài viết, kèm số báo cáo đang mở (`open_reports_count`), sắp xếp `created_at DESC`.
  3. Trả về danh sách gồm: nội dung bình luận (kể cả bản ghi đã `hidden` hoặc `deleted` để Admin tra cứu), tác giả, tiêu đề bài viết, trạng thái badge, liên kết nhảy thẳng đến đúng vị trí bình luận trên trang Public (`/posts/:slug#comment-:id`) để trả lời trong ngữ cảnh (`UC-22`), và các nút kiểm duyệt (`UC-59`, `UC-60`, `UC-61`, `UC-64`).
- **Luồng ngoại lệ:**
  - *Không có bình luận nào khớp bộ lọc:* Trả danh sách rỗng.
- **Hậu điều kiện:** Admin theo dõi nhanh toàn bộ hoạt động thảo luận trên blog.

#### UC-58: Xem danh sách báo cáo vi phạm (Reported Comments)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `status` (`open` mặc định | `resolved`), `page` (mặc định `1`), `limit` (mặc định `20`).
- **Luồng chính:**
  1. Admin mở tab **Báo cáo vi phạm (Reports)** trong `/admin/comments`.
  2. Backend truy vấn bảng `comment_reports` **gom nhóm theo `comment_id`**, sắp xếp ưu tiên các bình luận có `open_reports_count` cao nhất lên đầu (sau đó theo thời điểm báo cáo mới nhất).
  3. Trả về mỗi nhóm gồm: nội dung bình luận, trạng thái bình luận, tác giả, bài viết, tổng số báo cáo, danh sách chi tiết từng báo cáo (`reason`, `note`, `reporter_name`, `created_at`) và các nút thao tác (`UC-59`, `UC-61`, `UC-62`).
  4. Hiển thị badge đếm số bình luận có báo cáo `open` trên thanh điều hướng Admin để dễ chú ý.
- **Luồng ngoại lệ:**
  - *Không có báo cáo nào đang mở:* Hiển thị trạng thái sạch sẽ *"Không có báo cáo nào cần xử lý"*.
- **Hậu điều kiện:** Admin ưu tiên xử lý nhanh các bình luận bị báo cáo nhiều nhất.

#### UC-59: Ẩn bình luận (Hide Comment)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bình luận tồn tại và đang ở trạng thái `visible`.
- **Đầu vào:** `comment_id`, tùy chọn `moderation_note` (tối đa 300 ký tự, chỉ hiển thị nội bộ cho Admin).
- **Luồng chính:**
  1. Admin bấm **Ẩn (Hide)** trên bình luận từ màn hình `UC-57`, `UC-58` hoặc trực tiếp trên bài viết.
  2. Trong cùng một transaction:
     - Cập nhật `comments.status = hidden`, `moderated_by = current_admin_id`, `moderated_at = NOW()`, `moderation_note`.
     - Tự động cập nhật tất cả bản ghi `comment_reports` của `comment_id` đang ở trạng thái `open` sang `resolved` (`resolution = hidden`, `resolved_by = current_admin_id`, `resolved_at = NOW()`).
  3. Ghi **Audit Log** (`admin_comment_hidden`) và trả về `200 OK`.
  4. Trên Public Blog: không trả nội dung gốc (ẩn hoàn toàn nếu không có reply con `visible`, hoặc hiển thị placeholder *"Bình luận đã bị ẩn bởi quản trị viên"* nếu là comment gốc có reply con).
- **Luồng ngoại lệ:**
  - *Bình luận không tồn tại hoặc đã bị xóa (`deleted`):* Trả `404` / `409 Conflict`.
  - *Bình luận vốn đã ở trạng thái `hidden`:* Trả `200 OK` (idempotent).
- **Hậu điều kiện:** Bình luận vi phạm bị ẩn ngay lập tức khỏi Public Blog và hàng đợi báo cáo liên quan được đóng sạch.

#### UC-60: Khôi phục bình luận đã ẩn (Unhide Comment)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bình luận tồn tại và đang ở trạng thái `hidden`.
- **Đầu vào:** `comment_id`.
- **Luồng chính:**
  1. Admin bấm **Hiện lại (Unhide)** trên một bình luận đang bị ẩn trong `/admin/comments`.
  2. Backend xác minh trạng thái hiện tại là `hidden` (không cho phép khôi phục bình luận có `status = deleted` đã bị Member tự xóa).
  3. Cập nhật `comments.status = visible`, `moderated_by = current_admin_id`, `moderated_at = NOW()`.
  4. Ghi **Audit Log** (`admin_comment_unhidden`) và trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Bình luận không tồn tại hoặc đang ở trạng thái `deleted`:* Trả `404` / `409 Conflict`.
  - *Bình luận vốn đã `visible`:* Trả `200 OK` (idempotent).
- **Hậu điều kiện:** Bình luận hiển thị trở lại bình thường trên Public Blog.

#### UC-61: Xóa bình luận (Admin Delete Comment)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bình luận tồn tại và chưa ở trạng thái `deleted`.
- **Đầu vào:** `comment_id` (kèm hộp thoại xác nhận).
- **Luồng chính:**
  1. Admin bấm **Xóa bình luận** trong `/admin/comments` (hoặc trên bài viết) và xác nhận.
  2. Trong cùng một transaction:
     - Đánh dấu xóa mềm đúng bình luận được chọn (`status = deleted`, `deleted_at = NOW()`, `deleted_by = current_admin_id`), **giữ nguyên** các reply con hợp lệ bên dưới.
     - Tự động cập nhật toàn bộ `comment_reports` đang `open` của `comment_id` sang `resolved` (`resolution = deleted`, `resolved_by = current_admin_id`, `resolved_at = NOW()`).
  3. Ghi **Audit Log** (`admin_comment_deleted`) và trả về `204 No Content`.
  4. Trên Public Blog: ẩn hoàn toàn nếu không có reply con `visible`, hoặc hiển thị placeholder *"Bình luận đã bị xóa bởi quản trị viên"* nếu là comment gốc đang có reply con `visible`.
- **Luồng ngoại lệ:**
  - *Bình luận không tồn tại hoặc đã bị xóa:* Trả `404 Not Found` (hoặc idempotent `204`).
- **Hậu điều kiện:** Bình luận vi phạm bị gỡ khỏi giao diện công khai mà không làm ảnh hưởng bình luận hợp lệ của người khác.

#### UC-62: Đánh dấu đã xử lý báo cáo vi phạm (Resolve Report)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; bình luận có ít nhất 1 báo cáo đang ở trạng thái `open`.
- **Đầu vào:** `comment_id`, tùy chọn `resolution_note` (ghi chú nội bộ tối đa 300 ký tự).
- **Luồng chính:**
  1. Trong màn hình Báo cáo vi phạm (`UC-58`), Admin xác định bình luận không vi phạm và bấm **Bỏ qua báo cáo (Dismiss / Keep Visible)**.
  2. Backend cập nhật đồng loạt toàn bộ bản ghi `comment_reports` của `comment_id` có `status = open` sang `status = resolved`, `resolution = dismissed`, `resolved_by = current_admin_id`, `resolved_at = NOW()`, `resolution_note`.
  3. Giữ nguyên trạng thái `visible` của bình luận, ghi **Audit Log** (`admin_comment_reports_dismissed`) và trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Bình luận không tồn tại hoặc không còn báo cáo `open` nào:* Trả `404` / `200 OK` (idempotent).
- **Hậu điều kiện:** Nhóm báo cáo được đóng sạch khỏi hàng đợi Reports và bình luận hợp lệ tiếp tục hiển thị.

---

### Nhóm 13: Admin — Member Management

#### UC-63: Xem & Lọc danh sách Members
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `status` (`all` | `active` | `suspended`), `email_verified` (`all` | `true` | `false`), `q` (tìm theo tên hiển thị hoặc email), `sort` (`created_at_desc` mặc định | `last_login_desc`), `page` (mặc định `1`), `limit` (mặc định `20`, tối đa `100`).
- **Luồng chính:**
  1. Admin mở màn hình `/admin/members` và áp dụng bộ lọc/tìm kiếm.
  2. Backend truy vấn các tài khoản có `role = member` khớp điều kiện, kèm số bình luận (`comments_count`) và trạng thái nhận Newsletter (nối với `newsletter_subscribers`).
  3. Trả về danh sách gồm: avatar, tên, email, phương thức đăng nhập (Email/Google/GitHub), `email_verified`, `status`, `newsletter_subscribed`, `comments_count`, `created_at`, `last_login_at` cùng thao tác Khóa/Mở khóa (`UC-64`/`UC-65`).
- **Luồng ngoại lệ:**
  - *Không có Member nào khớp bộ lọc:* Trả danh sách rỗng.
- **Hậu điều kiện:** Admin nắm bắt nhanh tình hình cộng đồng độc giả đăng ký tài khoản.

#### UC-64: Khóa tài khoản Member (Suspend)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; tài khoản mục tiêu tồn tại với `role = member` và `status = active`.
- **Đầu vào:** `member_id`, tùy chọn `reason` (lý do nội bộ, tối đa 300 ký tự), tùy chọn `hide_all_comments` (boolean, mặc định `false`).
- **Luồng chính:**
  1. Admin bấm **Khóa tài khoản (Suspend)** trên một Member (từ `/admin/members` hoặc từ màn hình kiểm duyệt bình luận), tùy chọn nhập lý do và tick *"Ẩn toàn bộ bình luận cũ của tài khoản này"* rồi xác nhận.
  2. Backend kiểm tra tài khoản mục tiêu có `role = member` (chặn khóa tài khoản `admin` hoặc tự khóa chính mình).
  3. Trong cùng một transaction:
     - Cập nhật `users.status = suspended`, `suspended_at = NOW()`, `suspended_by = current_admin_id`, `suspended_reason`.
     - Thu hồi toàn bộ phiên đăng nhập đang hoạt động (`sessions.revoked_at = NOW()`).
     - Nếu `hide_all_comments = true`: chuyển toàn bộ bình luận đang `visible` của `member_id` sang `hidden` và đóng (`resolved`) các báo cáo `open` liên quan.
  4. Ghi **Audit Log** (`admin_member_suspended`) và trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Tài khoản mục tiêu không tồn tại:* Trả `404 Not Found`.
  - *Cố khóa tài khoản có `role = admin`:* Trả `403 Forbidden`.
  - *Tài khoản vốn đã bị khóa:* Trả `200 OK` (idempotent).
- **Hậu điều kiện:** Member bị đăng xuất tức thì và bị chặn đăng nhập/bình luận cho tới khi được mở khóa (`UC-65`).

#### UC-65: Mở khóa tài khoản Member (Unsuspend)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; tài khoản mục tiêu tồn tại với `role = member` và `status = suspended`.
- **Đầu vào:** `member_id`.
- **Luồng chính:**
  1. Admin bấm **Mở khóa (Unsuspend)** trên tài khoản Member trong `/admin/members`.
  2. Backend xác minh `role = member` và cập nhật `users.status = active`, `suspended_at = NULL`, `suspended_by = NULL`, `suspended_reason = NULL`.
  3. **Không** tự động hiện lại các bình luận đã từng bị ẩn (tránh khôi phục nhầm bình luận spam cũ; Admin tự dùng `UC-60` nếu cần).
  4. Ghi **Audit Log** (`admin_member_unsuspended`) và trả về `200 OK`.
- **Luồng ngoại lệ:**
  - *Tài khoản không tồn tại:* Trả `404 Not Found`.
  - *Tài khoản vốn đang `active`:* Trả `200 OK` (idempotent).
- **Hậu điều kiện:** Member có thể đăng nhập lại và sử dụng đầy đủ quyền bình luận/bookmarks.

---

### Nhóm 14: Admin — Newsletter Management

#### UC-66: Xem & Lọc danh sách Subscribers
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `status` (`all` | `subscribed` | `pending` | `unsubscribed` | `bounced`), `type` (`all` | `guest` | `member`), `q` (tìm theo email), `page` (mặc định `1`), `limit` (mặc định `20`, tối đa `100`).
- **Luồng chính:**
  1. Admin mở tab **Subscribers** tại `/admin/newsletter/subscribers`.
  2. Backend truy vấn bảng `newsletter_subscribers` theo bộ lọc, sắp xếp mới nhất trước (`created_at DESC`) kèm thống kê tổng số theo từng trạng thái.
  3. Trả về danh sách gồm: `email`, `status`, cờ liên kết tài khoản Member (`user_id IS NOT NULL`), `subscribed_at`, `unsubscribed_at`, `created_at`. *(Email bị hard bounce sẽ được Worker `UC-72` tự động đánh dấu `bounced` để loại khỏi các đợt gửi sau).*
- **Luồng ngoại lệ:**
  - *Chưa có Subscriber nào:* Hiển thị Empty State.
- **Hậu điều kiện:** Admin theo dõi rõ quy mô và chất lượng danh sách người nhận bản tin.

#### UC-67: Xem danh sách & chi tiết chiến dịch Newsletter
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `page`, `limit` (`20`) cho danh sách chiến dịch (`/admin/newsletter/campaigns`); hoặc `campaign_id` cho màn hình chi tiết (`/admin/newsletter/campaigns/:id`).
- **Luồng chính:**
  1. Admin mở tab **Campaigns** để xem lịch sử tất cả các đợt gửi Newsletter theo bài viết (mới nhất trước).
  2. Mỗi chiến dịch hiển thị: tiêu đề bài viết (giữ snapshot tiêu đề ngay cả khi bài bị xóa vĩnh viễn sau này), trạng thái (`queued` | `sending` | `completed` | `partial_failed` | `failed`), `total_recipients`, `sent_count`, `failed_count`, `started_at`, `completed_at`.
  3. Khi mở chi tiết `campaign_id`: hiển thị log chi tiết các người nhận gặp lỗi (`status = failed`, mã/thông báo lỗi từ Email Provider, số lần thử lại) và nút **Retry Failed** (`UC-68`) nếu còn địa chỉ lỗi.
  4. Không sử dụng tracking pixel (Open/Click rate) ở v1.0 để bảo vệ quyền riêng tư độc giả và tối ưu tỷ lệ vào Inbox.
- **Luồng ngoại lệ:**
  - *`campaign_id` không tồn tại:* Trả `404 Not Found`.
- **Hậu điều kiện:** Admin theo dõi minh bạch tiến độ và lỗi giao phát của từng chiến dịch Newsletter.

#### UC-68: Gửi lại các email thất bại trong chiến dịch (Retry Failed)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập; chiến dịch tồn tại ở trạng thái `partial_failed` hoặc `failed` và số lần retry thủ công `< 3`.
- **Đầu vào:** `campaign_id`.
- **Luồng chính:**
  1. Admin bấm **Gửi lại email lỗi (Retry Failed)** tại màn hình chi tiết chiến dịch (`UC-67`).
  2. Backend kiểm tra trạng thái chiến dịch (`partial_failed`/`failed`) và `retry_count < 3`.
  3. Trong transaction:
     - Lọc các bản ghi `newsletter_deliveries` của `campaign_id` có `status = failed` và subscriber tương ứng hiện vẫn có `status = subscribed` (bỏ qua toàn bộ địa chỉ đã `sent`, đã `unsubscribed` hoặc đã bị đánh dấu `bounced`).
     - Đặt các bản ghi đủ điều kiện về `status = pending`, tăng `campaign.retry_count = retry_count + 1`, cập nhật `campaign.status = queued`.
  4. Đẩy job gửi lại vào Queue cho `UC-72` và trả về `202 Accepted` kèm số lượng email sẽ thử gửi lại.
- **Luồng ngoại lệ:**
  - *Chiến dịch đang `queued`/`sending` hoặc đã `completed`:* Trả `409 Conflict`.
  - *Đã vượt quá 3 lần retry hoặc không còn địa chỉ đủ điều kiện:* Trả `400` / `422`.
- **Hậu điều kiện:** Chỉ các địa chỉ lỗi hợp lệ được đưa vào hàng đợi gửi lại; tuyệt đối không gửi trùng cho người đã nhận thành công.

---

### Nhóm 15: Admin — Analytics

#### UC-69: Xem Dashboard thống kê lượt đọc & tổng quan (Basic Analytics)
- **Actor:** Admin (Owner)
- **Tiền điều kiện:** Admin đã đăng nhập hợp lệ.
- **Đầu vào:** Query `range` (`7d` | `30d` mặc định | `90d` | `all`).
- **Luồng chính:**
  1. Admin mở trang chủ quản trị (`/admin`).
  2. Backend kiểm tra cache ngắn (**TTL 5 phút** trên Redis theo `range`); nếu miss thì truy vấn dữ liệu tổng hợp từ `posts`, `users`, `newsletter_subscribers`, `comment_reports`, `comments` và bảng tổng hợp theo ngày `post_views_daily` (nhẹ tải DB cho 1 VPS).
  3. Trả về 4 khối dữ liệu:
     - **KPI Cards:** Tổng bài viết (tách `published`, `draft`, `scheduled`), tổng Members, tổng Newsletter Subscribers (`subscribed`), tổng lượt xem trong kỳ chọn, số báo cáo bình luận `open`.
     - **Biểu đồ lượt xem theo ngày:** Điền đầy đủ chuỗi ngày trong kỳ (ngày không có lượt xem trả `0`).
     - **Top 5 bài viết đọc nhiều nhất** trong kỳ chọn.
     - **5 bình luận mới nhất** kèm liên kết nhanh tới màn hình Moderation (`UC-57`).
- **Luồng ngoại lệ:**
  - *Blog mới khởi tạo chưa có dữ liệu:* Trả về số liệu `0` và mảng rỗng sạch sẽ, không lỗi biểu đồ.
- **Hậu điều kiện:** Admin nắm nhanh sức khỏe nội dung và tăng trưởng lượt đọc trên blog.

---

### Nhóm 16: System & Background Workers

#### UC-70: Ghi nhận lượt xem bài viết (Track Post View)
- **Actor:** System (kích hoạt bất đồng bộ từ trình duyệt độc giả khi xem `UC-02`)
- **Tiền điều kiện:** Bài viết tồn tại với `status = published`, `deleted_at IS NULL` (không kích hoạt ở chế độ Preview `UC-33`).
- **Đầu vào:** `post_slug` (hoặc `post_id`) qua `POST /api/v1/content/posts/:slug/views` (gửi bằng `navigator.sendBeacon` / `fetch` phía client để không cản trở cache SSR/CDN).
- **Luồng chính:**
  1. Khi trang bài viết được mở trên trình duyệt, client gửi sự kiện ghi nhận lượt xem bất đồng bộ.
  2. Backend lọc các User-Agent bot/crawler phổ biến (Googlebot, Bingbot, curl, headless scrapers...) và xác minh bài viết đang `published`.
  3. Tính khóa chống lặp bảo vệ riêng tư `view:dedup:<post_id>:<SHA256(ip + ua + daily_salt)>` (tuyệt đối không lưu địa chỉ IP thô vào DB) và kiểm tra bằng Redis `SET NX EX 1800` (**TTL 30 phút**).
  4. Nếu là lượt xem hợp lệ mới: tăng bộ đếm đệm trên Redis (`HINCRBY view:buffer:<YYYY-MM-DD> <post_id> 1`).
  5. Trả về `204 No Content` cực nhanh (không chạm vào ghi DB đồng bộ).
  6. Định kỳ **mỗi 5 phút**, Background Worker lấy bộ đếm đệm từ Redis và batch upsert vào bảng `post_views_daily` đồng thời cộng dồn vào `posts.views_count`.
- **Luồng ngoại lệ:**
  - *Bị trùng trong cửa sổ 30 phút hoặc phát hiện bot:* Âm thầm bỏ qua và trả `204 No Content`.
  - *Redis tạm gián đoạn:* Ghi log cảnh báo và trả `204` (fail-open, không bao giờ làm lỗi trải nghiệm đọc bài).
- **Hậu điều kiện:** Lượt xem hợp lệ được thống kê chính xác, chịu tải đọc lớn trên 1 VPS mà không gây nghẽn ghi DB.

#### UC-71: Tự động xuất bản bài viết khi đến giờ hẹn (Scheduled Publisher Worker)
- **Actor:** System Worker (Scheduler chạy định kỳ mỗi **1 phút**)
- **Tiền điều kiện:** Worker chạy nền đang hoạt động và kết nối ổn định tới PostgreSQL & Redis.
- **Đầu vào:** Không (tự động quét theo đồng hồ UTC của hệ thống).
- **Luồng chính:**
  1. Mỗi 1 phút, Worker mở transaction và truy vấn các bài đến hạn: `WHERE status = 'scheduled' AND deleted_at IS NULL AND scheduled_at <= NOW() FOR UPDATE SKIP LOCKED` (đảm bảo không bao giờ xuất bản trùng ngay cả khi chạy nhiều instance).
  2. Với từng bài viết đủ hạn:
     - Kiểm tra lại điều kiện xuất bản (`title` & nội dung không rỗng).
     - Cập nhật `status = published`, `published_at = scheduled_at`, `scheduled_at = NULL`, `send_newsletter_on_publish = false`, tăng `version`.
     - Gọi `<<include>>` `UC-38` tạo Revision loại `publish`.
     - Nếu trước đó bài có `send_newsletter_on_publish = true` và chưa có chiến dịch Newsletter: tạo bản ghi `newsletter_campaign` ở trạng thái `queued`.
  3. Sau khi commit: xóa cache trang chủ, bài viết, các Tag liên quan, trang Tác giả, Sitemap và RSS; nếu có `newsletter_campaign` mới thì đẩy job vào Queue cho `UC-72`.
- **Luồng ngoại lệ:**
  - *Lỗi hạ tầng tạm thời (mất kết nối DB/Redis thoáng qua):* Rollback transaction, tự retry ở chu kỳ 1 phút tiếp theo (tối đa 5 lần).
  - *Lỗi dữ liệu không hợp lệ hoặc thất bại quá 5 lần:* Chuyển bài về `draft`, ghi Audit Log lỗi và gửi email cảnh báo cho Admin kiểm tra.
- **Hậu điều kiện:** Bài viết hẹn giờ tự động lên sóng chính xác trong sai số ≤ 1 phút và đồng bộ cache/Newsletter.

#### UC-72: Gửi email Newsletter bất đồng bộ theo batch (Newsletter Worker)
- **Actor:** System Worker (Queue Consumer nhận job từ `UC-34`, `UC-68`, `UC-71`)
- **Tiền điều kiện:** Chiến dịch `newsletter_campaigns` tồn tại ở trạng thái `queued`; Email Provider đã được cấu hình hợp lệ.
- **Đầu vào:** `campaign_id` từ hàng đợi công việc.
- **Luồng chính:**
  1. Worker khóa chiến dịch (chống xử lý đồng thời) và chuyển `campaign.status = sending`, `started_at = COALESCE(started_at, NOW())`.
  2. Nếu là lần gửi đầu tiên (chưa có danh sách `newsletter_deliveries`): snapshot toàn bộ địa chỉ có `newsletter_subscribers.status = subscribed` vào `newsletter_deliveries` với `status = pending` (ràng buộc `unique(campaign_id, subscriber_id)`) và cập nhật `total_recipients`.
  3. Render mẫu email dạng **Teaser / Digest** gọn đẹp: tiêu đề bài viết, ảnh bìa, đoạn tóm tắt (`excerpt`), nút CTA **"Đọc bài viết đầy đủ"** dẫn về `/posts/:slug`, kèm link hủy đăng ký riêng (`UC-29`) và header chuẩn **RFC 8058** (`List-Unsubscribe`, `List-Unsubscribe-Post`).
  4. Xử lý các dòng `pending` theo từng batch **50 email/lượt** tuân thủ rate limit của Email Provider:
     - Gửi thành công → đánh dấu `delivery.status = sent`, `sent_at = NOW()`.
     - Lỗi mạng/rate limit tạm thời → tự retry với exponential backoff tối đa 3 lần; nếu vẫn lỗi thì ghi `delivery.status = failed` kèm `error_message`.
     - Lỗi địa chỉ không tồn tại / hard bounce → ghi `delivery.status = failed` và tự động cập nhật `newsletter_subscribers.status = bounced` để loại khỏi các đợt gửi sau.
  5. Khi xử lý xong toàn bộ `pending`: cập nhật lại `sent_count`, `failed_count`, `completed_at = NOW()`, và chốt `campaign.status` (`completed` nếu `failed_count == 0`, `partial_failed` nếu có cả thành công lẫn thất bại, `failed` nếu thất bại toàn bộ).
- **Luồng ngoại lệ:**
  - *Worker khởi động lại giữa chừng:* Khi nhận lại job, chỉ lấy các bản ghi `newsletter_deliveries` còn `status = pending` nên **idempotent tuyệt đối**, không gửi trùng email.
  - *Danh sách subscriber rỗng (`total_recipients == 0`):* Chuyển thẳng sang `completed` ngay.
- **Hậu điều kiện:** Bản tin được phát đi an toàn, đúng chuẩn chống spam Gmail/Yahoo và không ảnh hưởng hiệu năng HTTP API.

#### UC-73: Xuất Sitemap động (`sitemap.xml`)
- **Actors:** System (phục vụ Search Engine Crawlers / Guest)
- **Tiền điều kiện:** Hệ thống đang hoạt động bình thường.
- **Đầu vào:** Yêu cầu `GET /sitemap.xml`.
- **Luồng chính:**
  1. Crawler hoặc người dùng truy cập `/sitemap.xml`.
  2. Backend kiểm tra cache XML trên Redis; nếu miss thì truy vấn và dựng 1 file XML duy nhất chuẩn Sitemaps Protocol (`Content-Type: application/xml; charset=utf-8`) gồm:
     - Trang chủ (`/`).
     - Các bài viết `status = published`, `deleted_at IS NULL` (`/posts/:slug`, kèm `<lastmod>`).
     - Các trang tĩnh `status = published`, `deleted_at IS NULL` (`/:slug`, kèm `<lastmod>`).
     - Các Tag có ≥ 1 bài viết `published` (`/tags/:slug`).
     - Các trang Tác giả Admin có ≥ 1 bài viết `published` (`/authors/:slug`).
  3. Loại trừ tuyệt đối các nội dung `draft`/`scheduled`/đã xóa và các route riêng tư/tìm kiếm (`/admin`, `/api`, `/search`, `/account`, `/bookmarks`, `/preview`, `/auth`).
  4. Lưu cache Redis (tự xóa cache ngay khi có sự kiện Publish/Update/Unpublish/Delete) và trả về kèm HTTP `Cache-Control` + `ETag`.
- **Luồng ngoại lệ:**
  - *Blog chưa có bài viết nào:* Vẫn trả XML hợp lệ chỉ chứa URL trang chủ (`/`).
- **Hậu điều kiện:** Công cụ tìm kiếm luôn lập chỉ mục đầy đủ và kịp thời mọi nội dung công khai.

#### UC-74: Xuất cấu hình thu thập dữ liệu (`robots.txt`)
- **Actors:** System (phục vụ Search Engine Crawlers tại `GET /robots.txt`)
- **Tiền điều kiện:** Biến môi trường `APP_ENV` và `PUBLIC_SITE_URL` đã được cấu hình.
- **Đầu vào:** Yêu cầu `GET /robots.txt`.
- **Luồng chính:**
  1. Crawler truy cập `/robots.txt`.
  2. Backend sinh nội dung `text/plain; charset=utf-8` tùy theo môi trường:
     - **Production (`APP_ENV = production`):** Cho phép `Allow: /`, chặn các route riêng tư/hệ thống (`Disallow: /admin/`, `/api/`, `/auth/`, `/account/`, `/bookmarks/`, `/preview/`, `/search`) và khai báo `Sitemap: <PUBLIC_SITE_URL>/sitemap.xml`.
     - **Staging / Local (`APP_ENV != production`):** Trả `User-agent: *` và `Disallow: /` để ngăn công cụ tìm kiếm lập chỉ mục nhầm bản thử nghiệm gây trùng lặp SEO.
  3. Trả về `200 OK` kèm HTTP `Cache-Control`.
- **Luồng ngoại lệ:**
  - *Thiếu cấu hình `PUBLIC_SITE_URL`:* Fail-safe không sinh dòng `Sitemap:` lỗi, ghi log cảnh báo khởi động.
- **Hậu điều kiện:** Công cụ tìm kiếm nhận đúng quy tắc thu thập dữ liệu theo từng môi trường.

#### UC-75: Xuất RSS Feed động (`rss.xml`)
- **Actors:** System (phục vụ RSS Readers / Guest tại `GET /rss.xml`)
- **Tiền điều kiện:** Hệ thống hoạt động bình thường; `site_settings` và `PUBLIC_SITE_URL` đã được cấu hình.
- **Đầu vào:** Yêu cầu `GET /rss.xml`.
- **Luồng chính:**
  1. Ứng dụng RSS Reader (Feedly, NetNewsWire, Inoreader...) hoặc người dùng truy cập `/rss.xml`.
  2. Backend kiểm tra cache XML trên Redis; nếu miss thì truy vấn **20 bài viết mới nhất** có `type = post`, `status = published`, `deleted_at IS NULL` (loại trừ hoàn toàn Static Pages, `draft`, `scheduled` và bài trong Thùng rác), sắp xếp `published_at DESC`.
  3. Sinh XML hợp lệ theo chuẩn **RSS 2.0** (`Content-Type: application/rss+xml; charset=utf-8`, kèm `atom:link rel="self"`):
     - Thông tin kênh lấy từ `site_settings` (`site_title`, `site_description`, `PUBLIC_SITE_URL`).
     - Mỗi `<item>` gồm: `<title>`, `<link>`, `<guid isPermaLink="true">`, `<pubDate>` (RFC 2822), `<dc:creator>` (tên tác giả), các `<category>` (Tags), `<enclosure>` (ảnh bìa nếu có), `<description>` (tóm tắt `excerpt`) và `<content:encoded>` (toàn văn `content_html` đã sanitize chuẩn Ghost RSS trong khối `CDATA`).
  4. Lưu cache Redis (tự động xóa cache khi Publish/Update/Unpublish/Delete bài viết hoặc đổi `site_settings`) và trả về kèm HTTP `Cache-Control` + `ETag`.
- **Luồng ngoại lệ:**
  - *Chưa có bài viết nào được xuất bản:* Vẫn trả XML RSS 2.0 hợp lệ với danh sách `<item>` rỗng.
- **Hậu điều kiện:** Độc giả sử dụng trình đọc RSS luôn nhận được 20 bài viết mới nhất đầy đủ nội dung và chuẩn định dạng.
