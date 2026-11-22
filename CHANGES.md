# Danh sách thay đổi so với bản gốc

## Bảo mật & xác thực
| # | Lỗi gốc | Cách sửa |
|---|---------|----------|
| 1 | Đăng nhập bỏ qua kết quả Firebase, nhập gì cũng vào được | `LoginActivity` chỉ tạo session và vào app trong `onSuccess`; `onError` hiện thông báo tiếng Việt (sai mật khẩu, mất mạng, thử quá nhiều lần...). `MainActivity` cũng yêu cầu có người dùng Firebase đang đăng nhập |
| 2 | Đăng ký nuốt lỗi Firebase nhưng vẫn báo thành công | `RegisterActivity` kiểm tra dữ liệu đầu vào, chỉ chuyển màn hình khi tạo tài khoản thành công |
| 3 | Mật khẩu lưu plaintext trong SQLite, truyền qua biến static `UserDataBridge` | Xóa bảng `users` (migration v2), xóa `UserDataBridge`; tên đăng nhập truyền bằng Intent extra, không truyền mật khẩu. `allowBackup=false` |
| 4 | Đổi mật khẩu không kiểm tra mật khẩu cũ, chỉ sửa SQLite, luôn báo thành công | `reauthenticate` bằng mật khẩu hiện tại rồi `updatePassword` trên Firebase Auth; báo đúng kết quả |
| 5 | Đăng xuất không đăng xuất Firebase | Gọi `signOut()` + xóa session, xóa back stack |

## Chức năng
| # | Lỗi gốc | Cách sửa |
|---|---------|----------|
| 6 | Khám phá không có nút Pass/Like/SuperLike, không chuyển được hồ sơ | Thêm hàng nút; `LikeManager` lưu Like/SuperLike/Pass theo tài khoản; hồ sơ đã xử lý không hiện lại; màn hình "đã xem hết" có nút xem lại hồ sơ đã bỏ qua |
| 7 | "Thích lại" luôn Match, Match không được lưu, tab Tin nhắn hiện 3 người cố định và hội thoại giả | `LikeManager` quyết định Match, lưu lại; tab Kết nối không hiện lại người đã xử lý; tab Tin nhắn dựng từ Match thật + tin nhắn thật |
| 8 | Nút "Gửi lời thích" ở trang chi tiết mở chat ngay | Like thật, chỉ mở chat khi Match; nút phản ánh trạng thái |
| 9 | "Realtime" giả, lịch sử chat giả được tạo sẵn | Đổi tên `RealtimeDbHelper` → `ChatRepository`, nói rõ là chế độ demo (header chat ghi "Chế độ demo · tự động trả lời"), bỏ lịch sử giả, bỏ dependency `firebase-database` không dùng |
| 10 | Báo cáo chỉ là Toast "sẽ kiểm tra trong 24h" | Ghi vào Firestore `reports`; thông báo thành công / thất bại đúng thực tế (`SafetyHelper`, dùng chung cho chi tiết hồ sơ và chat) |
| 11 | Chặn theo **tên** (trùng tên chặn nhầm), dùng chung mọi tài khoản | Chặn theo ID hồ sơ, tách theo từng tài khoản |
| 12 | Thống kê hồ sơ cố định 124 / 18 / 95% | Tính từ dữ liệu thật (lượt thích nhận, số Match, % hoàn thiện hồ sơ) |
| 13 | Hồ sơ "của tôi" dùng chung giữa các tài khoản trên một máy, tên mặc định cố định | Lưu riêng theo tài khoản; tên mặc định lấy từ tên đăng nhập |
| 14 | Nội dung bịa ở trang chi tiết ("Hoạt động: CLB Âm nhạc, Đội Tình nguyện", "Sở thích chung") | Hiển thị đúng sở thích / trường của hồ sơ |
| 15 | Tuổi nhập sai bị âm thầm đổi thành 20 | Kiểm tra: phải là số từ 18 đến 99 |

## Dữ liệu & ổn định
| # | Lỗi gốc | Cách sửa |
|---|---------|----------|
| 16 | `onUpgrade` xóa toàn bộ bảng | Migration v1→v2 bằng `ALTER TABLE`, chỉ xóa bảng `users` (chứa mật khẩu) |
| 17 | Lịch sử chat sắp theo chuỗi "HH:mm" (sai khi qua ngày), khóa theo tên đối phương, hai tài khoản đè nhau | Thêm `created_at`, `owner`, `partner_id`; khóa gộp; thêm chỉ số; hiển thị "Hôm qua"/ngày ở danh sách trò chuyện; chấm chưa đọc hoạt động |
| 18 | Đổi tab làm mất bộ lọc | `DiscoveryFilterState` (ViewModel gắn với `MainActivity`); xoay màn hình không nhảy về tab đầu |
| 19 | Ảnh chọn từ thư viện chỉ lưu URI tạm, có thể mất quyền đọc | `ImageStore` sao chép vào bộ nhớ riêng của app (thu nhỏ ≤1600px, xoay đúng chiều, bỏ EXIF/GPS) |
| 20 | Trả lời tự động nhận nhầm "hi" trong từ khác (vd "this") | So khớp theo từ nguyên vẹn |
| 21 | Thông báo mẫu có sự kiện không có thật ("vừa ghép đôi với Bảo Ngọc") | Chỉ giữ thông báo đúng với dữ liệu demo |
| 22 | Ép đăng nhập ngay khi mở app làm giảm trải nghiệm người dùng | Thêm Chế độ khách (dùng thử không cần đăng nhập); gom kiểm tra qua `AuthGate` hiện BottomSheet "Đăng nhập để tiếp tục"; các tab Kết nối/Tin nhắn/Hồ sơ hiện trạng thái rỗng + nút Đăng nhập |
| 23 | Thiếu màn hình phân tích cộng đồng sinh viên | Bổ sung tab thứ 5 "Thống kê" với 250 người đã Match (dữ liệu mô phỏng sinh bằng seed cố định 42L: 182 nam, 66 nữ, 2 khác), 6 biểu đồ MPAndroidChart sinh động, KPI counter animation, nhận xét tự động và màn hình `MatchedUsersActivity` cho phép tìm kiếm, lọc, sắp xếp |

## Dọn dẹp repo
- Chuyển `.docx`, script Python và tài liệu đặc tả vào `docs/` (đã cập nhật tài liệu theo bản sửa); xóa file rỗng `github.gitignore`.
- Thêm `README.md` (cách build, rules Firestore, kịch bản demo).

## Chưa làm (cố ý)
- Match / chat đa người dùng thật giữa hai thiết bị: cần thiết kế backend + Security Rules và cần thử trên project Firebase thật. Xem mục "Phần còn là demo" trong `README.md`.
- Ảnh mẫu vẫn là hình gradient; `release` vẫn tắt tối ưu hóa như bản gốc.
