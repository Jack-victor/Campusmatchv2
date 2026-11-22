# 🎓 MASTER SPECIFICATION & DÀN Ý TOÀN BỘ NỘI DUNG DỰ ÁN CAMPUSMATCH
*(Tài liệu Đặc tả Chi tiết & Dàn ý Toàn bộ Chức năng, Sơ đồ, CSDL và Code trong App)*

---

## 📌 PHẦN MỞ ĐẦU
- **Tên đề tài:** Xây dựng ứng dụng kết nối và ghép đôi sinh viên trong khuôn viên Đại học (CampusMatch)
- **Tác giả:** Nguyễn Đức Thuận (MSSV: 2408)
- **Chuyên ngành:** Công nghệ Thông tin - Đại học Quốc gia TP. Hồ Chí Minh

> **📝 Bản sửa lỗi:** tài liệu này đã được cập nhật theo bản code đã sửa (xem `README.md` và `CHANGES.md`). Một số mục khác trong tài liệu còn nhắc "bộ 10 ảnh" / "Realtime"; thực tế: hồ sơ mẫu có bộ ảnh gradient nhiều ảnh, hồ sơ cá nhân tối đa 5 ảnh, và chat là chế độ demo cục bộ.
- **Kiến trúc App:** Android Native Java (Target SDK 37), Material Design 3, Google Firebase Cloud (Authentication, Firestore), SQLite Local Database (`CampusMatchDbHelper`).

---

## 🛠️ CHƯƠNG 1: BẢNG PHÂN TÍCH TOÀN BỘ 12 NHÓM CHỨC NĂNG CÓ TRONG APP

| Mã | Tên Nhóm Chức Năng | Mô Tả Hoạt Động Chi Tiết Trong Code & App | Các File Java / Layout XML Xử Lý |
| :---: | :--- | :--- | :--- |
| **F01** | **Đăng ký Tài khoản** | Nhập Username, Password, Confirm Pass, tích chọn xác minh sinh viên. Tài khoản được tạo trên Firebase Auth (không lưu mật khẩu trên máy). Chỉ báo thành công khi Firebase xác nhận; lỗi (trùng tên, mật khẩu yếu, mất mạng...) được hiển thị rõ. | `RegisterActivity.java`, `activity_register.xml`, `FirebaseRepository.java` |
| **F02** | **Đăng nhập Hệ thống** | Nhập Username/Pass, tự điền tên đăng nhập vừa đăng ký (qua Intent extra, không truyền mật khẩu). Phiên `SessionManager` chỉ được tạo sau khi Firebase Auth xác thực thành công; sai mật khẩu bị từ chối. | `LoginActivity.java`, `activity_login.xml`, `SessionManager.java` |
| **F03** | **Trang chủ Khám phá** | Hiển thị thẻ Profile tối giản (Tên, Tuổi, Trường/Ngành, Vị trí). Lướt bộ 10 ảnh bằng tap trái/phải. Nút Pass, SuperLike, Like hoạt động thật (lưu theo tài khoản, hồ sơ đã xử lý không hiện lại; Match khi đối phương đã thích bạn). Tự động ẩn người bị chặn. Bộ lọc được giữ khi đổi tab. | `DiscoveryFragment.java`, `fragment_discovery.xml` |
| **F04** | **Bộ lọc Thông minh** | Lọc sinh viên theo **Sở thích** (Cà phê, Guitar, Coding,...), **Nơi ở** (Thủ Đức, Q1, Bình Thạnh,...), **Độ tuổi** (18-20, 21-23). Giao diện AlertDialog chọn tiêu chí. | `DiscoveryFragment.java` (`showFilterDialog`, `applyFilters`) |
| **F05** | **Xem Chi tiết Hồ sơ** | Xem Bio đầy đủ, Sở thích, lướt bộ ảnh mẫu có chỉ số `1/N`. Nút Gửi lời thích (phản ánh trạng thái: chưa thích / đã gửi / đã Match), Báo cáo & Chặn tài khoản. | `ProfileDetailFragment.java`, `fragment_profile_detail.xml` |
| **F06** | **Tab Kết nối (Ai thích bạn)** | Hiển thị danh sách người đã thích / gửi SuperLike cho bạn. Bấm xem profile chi tiết trước khi bấm Thích lại (Match). Kết quả Match / Bỏ qua được lưu nên không hiện lại sau khi mở lại tab. | `ConnectFragment.java`, `fragment_connect.xml`, `PendingLikeAdapter.java`, `item_pending_like.xml` |
| **F07** | **Tab Tin nhắn & Matches** | Hàng avatar Matches (lấy từ các Match thật của tài khoản) & danh sách cuộc trò chuyện đã có tin nhắn, sắp theo thời gian, có chấm chưa đọc. Bấm để mở khung Chat. | `MessagesFragment.java`, `fragment_messages.xml`, `ConversationAdapter.java`, `item_conversation.xml` |
| **F08** | **Trò chuyện (chế độ demo)** | Khung nhắn tin kiểu Messenger: bóng xám/gradient, nút Like 👍 / Send 🚀 tự động chuyển đổi. Tin nhắn lưu SQLite theo tài khoản + đối phương, sắp xếp theo thời gian thực; đối phương là hồ sơ mẫu nên **tự động trả lời sau 3 giây** (không phải chat giữa hai thiết bị). | `ChatActivity.java`, `activity_chat.xml`, `ChatMessageAdapter.java`, `ChatRepository.java` |
| **F09** | **Trang Hồ sơ của Tôi** | Hiển thị thông tin cá nhân, thanh thống kê tính từ dữ liệu thật (Lượt thích nhận được, Matches, % hoàn thiện hồ sơ), tối đa 5 ảnh cá nhân, nút Chỉnh sửa, Đổi mật khẩu, Đăng xuất có Dialog xác nhận. | `MyProfileFragment.java`, `fragment_my_profile.xml` |
| **F10** | **Chỉnh sửa Hồ sơ & Ảnh** | Sửa Tên, Tuổi (18-99), Vị trí, Trường, Ngành, Bio, Sở thích. Chọn avatar + tối đa 5 ảnh từ Thư viện; ảnh được sao chép vào bộ nhớ riêng của app (thu nhỏ, bỏ GPS/EXIF) nên không mất sau khi khởi động lại. Phần chữ của hồ sơ được đồng bộ lên Firestore. | `EditProfileActivity.java`, `activity_edit_profile.xml`, `MockDataProvider.java` |
| **F11** | **Đổi mật khẩu & Cài đặt** | Nhập MK hiện tại, MK mới, xác nhận. App xác thực lại bằng MK hiện tại (reauthenticate) rồi mới cập nhật mật khẩu trên Firebase Auth. | `ChangePasswordActivity.java`, `activity_change_password.xml`, `FirebaseRepository.java` |
| **F12** | **An toàn: Báo cáo & Chặn** | Chọn lý do báo cáo ➔ báo cáo được ghi vào Firestore (`reports`), thông báo phản ánh đúng kết quả gửi. Chặn tài khoản (lưu theo ID, riêng từng tài khoản) ➔ ẩn người đó khỏi Khám phá, Kết nối, Tin nhắn. | `BlockManager.java`, `SafetyHelper.java`, `ProfileDetailFragment.java`, `ChatActivity.java` |

---

## 📊 CHƯƠNG 2: HƯỚNG DẪN CHI TIẾT CÁCH VẼ TOÀN BỘ CÁC SƠ ĐỒ (DIAGRAMS)

### **2.1. Danh sách 19 Use Cases (Use Case Diagram)**
- **Tác nhân chính:** Sinh viên (Student)
- **19 Use Cases:**
  1. `UC01`: Đăng ký tài khoản (Register)
  2. `UC02`: Đăng nhập hệ thống (Login)
  3. `UC03`: Đăng xuất (Logout confirmation)
  4. `UC04`: Xem thẻ quẹt Khám phá (View Cards)
  5. `UC05`: Lướt xem bộ 10 ảnh cá nhân (Swipe 10 Photos)
  6. `UC06`: Lọc theo Sở thích, Nơi ở, Độ tuổi (Filter Profiles)
  7. `UC07`: Bấm Pass / SuperLike / Like (Pass/Like Card)
  8. `UC08`: Xem chi tiết hồ sơ đối phương (View Detail Profile)
  9. `UC09`: Xem danh sách Ai đã thích bạn (View Pending Likes)
  10. `UC10`: Thích lại (Match Back)
  11. `UC11`: Xem danh sách trò chuyện & Matches (View Conversations)
  12. `UC12`: Soạn và Gửi tin nhắn Messenger (Send Message)
  13. `UC13`: Tự động gửi nút Like 👍 (Send Quick Like)
  14. `UC14`: Nhận tin nhắn thời gian thực (Receive Realtime Message)
  15. `UC15`: Xem trang Hồ sơ cá nhân của tôi (View My Profile)
  16. `UC16`: Chỉnh sửa thông tin cá nhân & Upload 10 ảnh (Edit Profile & Photos)
  17. `UC17`: Đổi mật khẩu (Change Password)
  18. `UC18`: Báo cáo vi phạm (Report User)
  19. `UC19`: Chặn người dùng (Block User)

### **2.2. Sơ đồ Luồng Dữ liệu (DFD)**
- **DFD Mức 0 (Sơ đồ Ngữ cảnh):**
  - Tác nhân: Sinh viên (Student)
  - Hệ thống: [Ứng dụng CampusMatch]
  - Luồng vào: Đăng ký/Đăng nhập, Tiêu chí lọc, Lượt thích, Tin nhắn, Ảnh 10 tấm, Lệnh chặn/báo cáo.
  - Luồng ra: Danh sách quẹt thẻ, Match thành công, Tin nhắn Messenger Realtime, Thông báo.
- **DFD Mức 1 (5 Tiến trình):**
  - `1.0` Quản lý Tài khoản & Hồ sơ cá nhân (Kho dữ liệu: `users`, `my_profile`, `custom_photos_10`)
  - `2.0` Đề xuất & Ghép đôi Matching (Kho dữ liệu: `pending_likes`, `matches`)
  - `3.0` Trò chuyện Messenger Real-time (Kho dữ liệu: `chat_messages`)
  - `4.0` Quản lý An toàn & Bảo mật (Kho dữ liệu: `blocked_users`, `reports`)
  - `5.0` Quản lý Thông báo & Cài đặt (Kho dữ liệu: `notifications`)

### **2.3. Sơ đồ Tuần tự (Sequence Diagram - 3 Luồng tiêu biểu)**
1. **Luồng Nhắn tin Messenger Realtime:**
   `Student` ➔ `ChatActivity` ➔ `ChatRepository` ➔ `CampusMatchDbHelper (SQLite)` + phản hồi tự động (demo) ➔ `ChatMessageAdapter` ➔ `Screen`.
2. **Luồng Tải bộ 10 ảnh cá nhân:**
   `Student` ➔ `MyProfileFragment / EditProfileActivity` ➔ `Photo Picker (Gallery)` ➔ `SharedPreferences / Firebase Storage` ➔ `Profile Card`.
3. **Luồng Báo cáo & Chặn người dùng:**
   `Student` ➔ `ProfileDetailFragment / ChatActivity` ➔ `BlockManager` ➔ `Filter Auto-Exclude` ➔ `DiscoveryFragment / ConnectFragment`.

---

## 🗄️ CHƯƠNG 3: CẤU TRÚC CƠ SỞ DỮ LIỆU & BẢNG MÃ NGUỒN CHI TIẾT

### **3.1. CSDL SQLite Local (`CampusMatchDbHelper.java`)**

> **Bảng `users` đã được loại bỏ (DB v2).** Mật khẩu không còn được lưu trên máy; xác thực hoàn toàn do Firebase Authentication đảm nhiệm.

#### Bảng `chat_messages` (v2)
| Tên Cột | Kiểu Dữ Liệu | Ràng Buộc | Ý Nghĩa |
| :--- | :--- | :--- | :--- |
| `msg_id` | TEXT | PRIMARY KEY | Khóa gộp `owner|partner_id|msg_...` để hai tài khoản không ghi đè nhau |
| `owner` | TEXT | NOT NULL | Khóa tài khoản đang đăng nhập (Firebase UID) |
| `partner_id` | TEXT | NOT NULL | ID hồ sơ đối phương |
| `text` | TEXT | | Nội dung tin nhắn / Emoji Like 👍 |
| `timestamp` | TEXT | | Giờ hiển thị (HH:mm) |
| `created_at` | INTEGER | NOT NULL | Mốc thời gian (ms) dùng để sắp xếp |
| `is_sent_by_me` | INTEGER | | `1` = Tôi gửi, `0` = Đối phương gửi |

#### Bảng `notifications`
| Tên Cột | Kiểu Dữ Liệu | Ràng Buộc | Ý Nghĩa |
| :--- | :--- | :--- | :--- |
| `notif_id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Mã thông báo |
| `title` | TEXT | NOT NULL | Tiêu đề thông báo |
| `content` | TEXT | NOT NULL | Nội dung chi tiết |
| `time` | TEXT | NOT NULL | Thời gian gửi |

---

### **3.2. Bảng Danh sách Chi tiết 20 File Code Java & XML Layout**

| STT | Tên File | Loại File | Vị Trí & Vai Trò Trong Dự Án |
| :---: | :--- | :--- | :--- |
| 1 | `MainActivity.java` | Java Activity | Quản lý Container 4 Tab BottomNavigationView (Khám phá, Kết nối, Tin nhắn, Hồ sơ) |
| 2 | `activity_main.xml` | XML Layout | Layout chính chứa `fragmentContainer` & `BottomNavigationView` |
| 3 | `DiscoveryFragment.java` | Java Fragment | Quẹt thẻ, lướt bộ 10 ảnh (tap trái/phải), lọc Sở thích/Nơi ở/Độ tuổi, tự động ẩn người bị chặn |
| 4 | `fragment_discovery.xml` | XML Layout | Layout trang chủ tối giản chuẩn 100% theo ảnh mẫu, thẻ ảnh lớn không bị chữ đè |
| 5 | `ConnectFragment.java` | Java Fragment | Xem danh sách 'Ai đã thích bạn', xem profile chi tiết & Thích lại (Match) |
| 6 | `fragment_connect.xml` | XML Layout | Layout danh sách Pending Likes & nhãn ⭐ Super Like / 💖 Đã thích bạn |
| 7 | `PendingLikeAdapter.java` | Java Adapter | Adapter hiển thị danh sách người đã thích bạn kèm nút Thích lại & Bỏ qua |
| 8 | `item_pending_like.xml` | XML Layout | Layout từng dòng người dùng đã thích bạn |
| 9 | `MessagesFragment.java` | Java Fragment | Quản lý danh sách Matches mới nhất & các cuộc trò chuyện Messenger gần đây |
| 10 | `fragment_messages.xml` | XML Layout | Layout danh sách trò chuyện & hàng avatar Matches mới |
| 11 | `ConversationAdapter.java` | Java Adapter | Adapter hiển thị danh sách cuộc hội thoại gần đây kèm báo unread |
| 12 | `item_conversation.xml` | XML Layout | Layout dòng trò chuyện gần đây |
| 13 | `MyProfileFragment.java` | Java Fragment | Trang cá nhân của tôi, thanh thống kê, bộ 10 ảnh cá nhân, nút Chỉnh sửa, Đổi MK, Đăng xuất xác nhận |
| 14 | `fragment_my_profile.xml` | XML Layout | Layout trang hồ sơ cá nhân đầy đủ |
| 15 | `ProfileDetailFragment.java` | Java Fragment | Xem chi tiết đối phương, lướt 10 ảnh (`1/10`), nút Gửi lời thích, Báo cáo & Chặn |
| 16 | `fragment_profile_detail.xml` | XML Layout | Layout trang xem chi tiết hồ sơ người khác |
| 17 | `ChatActivity.java` | Java Activity | Màn hình Chat Messenger Real-time, bong bóng xám/gradient, nút Like 👍/Send 🚀 |
| 18 | `activity_chat.xml` | XML Layout | Layout khung Chat Messenger với header chấm xanh online 🟢 |
| 19 | `ChatMessageAdapter.java` | Java Adapter | Adapter hiển thị bóng tin nhắn chat kèm avatar người nhận bên trái |
| 20 | `item_chat_message_sent.xml` | XML Layout | Layout tin nhắn gửi đi Messenger (Gradient xanh dương) |
| 21 | `item_chat_message_received.xml` | XML Layout | Layout tin nhắn nhận về Messenger (Nền xám `#E4E6EB` + Avatar bên trái) |
| 22 | `EditProfileActivity.java` | Java Activity | Chỉnh sửa Tên/Tuổi/Vị trí/Bio & Tải bộ 10 ảnh thực tế từ Thư viện thiết bị |
| 23 | `activity_edit_profile.xml` | XML Layout | Layout màn hình chỉnh sửa hồ sơ & bộ 10 ảnh cá nhân |
| 24 | `ChangePasswordActivity.java` | Java Activity | Màn hình cập nhật mật khẩu mới trực tiếp vào SQLite/Firebase |
| 25 | `activity_change_password.xml` | XML Layout | Layout màn hình đổi mật khẩu |
| 26 | `NotificationActivity.java` | Java Activity | Màn hình trung tâm quản lý thông báo tương tác thời gian thực |
| 27 | `activity_notification.xml` | XML Layout | Layout danh sách thông báo |
| 28 | `NotificationAdapter.java` | Java Adapter | Adapter hiển thị thông báo |
| 29 | `item_notification.xml` | XML Layout | Layout dòng thông báo |
| 30 | `FirebaseRepository.java` | Java Data Class | Xác thực đăng ký/đăng nhập trực tuyến qua Firebase Auth Cloud & Firestore Sync |
| 31 | `ChatRepository.java` | Java Data Class | Quản lý chat cục bộ (SQLite) + trả lời tự động chế độ demo, thông báo tin mới cho giao diện (Observer) |
| 32 | `CampusMatchDbHelper.java` | Java Data Class | SQLite OpenHelper lưu trữ Chat Messages (theo tài khoản + đối phương) và Notifications; nâng cấp v1→v2 không mất dữ liệu |
| 33 | `BlockManager.java` | Java Data Class | Quản lý danh sách người dùng bị chặn, tự động lọc khỏi toàn app |
| 34 | `MockDataProvider.java` | Java Data Class | Bộ dữ liệu sinh viên mẫu ĐHQG TP.HCM & quản lý bộ 10 ảnh MyProfile |
| 35 | `UserProfile.java` | Java Model | Model thông tin sinh viên, danh sách 10 ảnh, sở thích, vị trí, tích xanh |
| 36 | `ChatMessage.java` | Java Model | Model tin nhắn chat (id, text, timestamp, isSentByMe) |
| 37 | `Conversation.java` | Java Model | Model cuộc trò chuyện gần đây |

---

## 🧪 CHƯƠNG 4: MA TRẬN KIỂM THỬ TỔNG HỢP (8 TEST CASES)

| Mã | Tên Chức Năng Kiểm Thử | Các Bước Thực Hiện | Kết Quả Mong Đợi & Thực Tế |
| :---: | :--- | :--- | :--- |
| **TC01** | Đăng ký & Đăng nhập | Nhập username/pass ➔ Bấm Đăng ký ➔ Mở Login tự điền ➔ Bấm Login | Thành công 100%, xác thực Firebase Auth Cloud & mở Trang chủ. |
| **TC02** | Quẹt thẻ & Lướt 10 ảnh | Chạm vào bên phải/bên trái thẻ profile ở Trang chủ | Ảnh chuyển mượt mà, vạch chỉ số chạy chuẩn từ 1 đến 10. |
| **TC03** | Bộ lọc tìm kiếm | Bấm nút Bộ Lọc ➔ Chọn Sở thích 'Coding', Nơi ở 'Thủ Đức' | Danh sách tự động lọc chính xác theo tiêu chí. |
| **TC04** | Kết nối & Thích lại | Vào tab Kết nối ➔ Bấm vào thẻ xem profile ➔ Bấm 'Thích lại' | Báo Match thành công & mở thẳng khung Chat Messenger. |
| **TC05** | Nhắn tin Realtime | Gõ văn bản ➔ Nút chuyển Send 🚀 ➔ Bấm Gửi ➔ Tự động trả lời | Tin nhắn hiển thị ngay, lưu SQLite & nhận phản hồi sau 3s. |
| **TC06** | Tải bộ 10 ảnh cá nhân | Vào Hồ sơ ➔ Sửa hồ sơ ➔ Chạm vào ô ảnh ➔ Chọn ảnh từ Thư viện | Ảnh mới cập nhật hiển thị mượt mà trên trang cá nhân & thẻ quẹt. |
| **TC07** | Báo cáo & Chặn tài khoản | Vào xem profile đối phương ➔ Bấm 'Chặn tài khoản' | Tài khoản bị chặn tự động biến mất khỏi toàn bộ ứng dụng. |
| **TC08** | Đăng xuất có xác nhận | Vào Hồ sơ ➔ Bấm 'Đăng xuất' ➔ Hiện Dialog xác nhận | Hiện Dialog hỏi chuẩn, chọn Đăng xuất chuyển về màn Login. |
