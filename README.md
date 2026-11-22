# CampusMatch (bản đã sửa lỗi)

Ứng dụng Android (Java) kết nối sinh viên trong khuôn viên đại học. Danh sách thay đổi chi tiết: xem `CHANGES.md`.

## Cài đặt để build

1. Mở thư mục này bằng Android Studio.
2. Tạo project trên [Firebase Console](https://console.firebase.google.com), thêm app Android với package `com.example.campusmatch`, tải **`google-services.json`** và đặt vào `app/`.
   File này nằm trong `.gitignore` nên clone về sẽ **không có sẵn**; thiếu nó thì build sẽ lỗi.
3. Trong Firebase Console:
   - **Authentication → Sign-in method**: bật **Email/Password**.
   - **Firestore Database**: tạo database, rồi đặt Rules như bên dưới (cần cho đồng bộ hồ sơ và báo cáo; app vẫn chạy nếu chưa bật, chỉ hai tính năng này sẽ báo lỗi / bỏ qua).

```
rules_version = '2';
service cloud.firestore {
  match /databases/{db}/documents {
    match /users/{uid} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == uid;
    }
    match /reports/{id} {
      allow create: if request.auth != null;
      allow read, update, delete: if false;
    }
  }
}
```

## Chạy thử (kịch bản demo)

1. **Dùng thử (Chế độ khách)**: Mở app lần đầu vào thẳng tab **Khám phá** xem hồ sơ mẫu, đổi ảnh, lọc tiêu chí và mở tab **Thống kê**. Khi bấm Like/Super Like/Nhắn tin hoặc chuyển sang các tab Kết nối/Tin nhắn/Hồ sơ, app hiện BottomSheet yêu cầu Đăng nhập.
2. **Đăng ký** tài khoản (tên đăng nhập 3-30 ký tự hoặc email, mật khẩu ≥ 6 ký tự) → app chuyển sang Đăng nhập với tên đăng nhập đã điền sẵn.
3. **Đăng nhập** (sai mật khẩu sẽ bị từ chối).
4. Tab **Khám phá**: dùng nút ✕ / ⭐ / 💖. Thích **Minh Anh, Bảo Ngọc, Khánh Linh hoặc Thanh Thảo** (những người đã thích bạn) → *It's a Match*. Thích Hoàng Nam → chỉ gửi lượt thích, chưa Match.
5. Tab **Kết nối**: danh sách người đã thích bạn; "Thích lại" → Match (được lưu).
6. Tab **Tin nhắn**: hàng Match và các cuộc trò chuyện; mở chat, gửi tin, đối phương tự động trả lời sau 3 giây.
7. Tab **Thống kê**: xem các KPI đếm số và 6 biểu đồ tương tác MPAndroidChart (Donut giới tính, Cột độ tuổi, Xu hướng 12 tuần, Top 8 sở thích, Phân bố năm học & giới tính, Khung giờ). Mở danh sách xem chi tiết 250 người đã Match với tính năng tìm kiếm, lọc Nam/Nữ, sắp xếp.
8. Tab **Hồ sơ**: sửa hồ sơ, đổi ảnh, đổi mật khẩu (phải nhập đúng mật khẩu hiện tại), đăng xuất (về chế độ khách).

## Phần còn là demo (nói rõ trong báo cáo)

- Hồ sơ người khác là **dữ liệu mẫu** (`MockDataProvider`); ảnh mẫu là hình gradient.
- **Thống kê 250 người đã Match** là dữ liệu mô phỏng được sinh chuẩn bằng `MatchAnalyticsProvider` với seed cố định `42L` để minh họa tính năng phân tích cộng đồng sinh viên.
- **Match / chat chưa đa người dùng thật**: Match được quyết định bằng danh sách "đã thích bạn" mẫu, chat lưu trên máy và đối phương trả lời tự động. Giao diện ghi rõ "Chế độ demo". Để làm thật cần backend (ví dụ Firestore cho `users`, `likes`, `matches` + Realtime Database/Firestore cho tin nhắn) và Security Rules tương ứng; chỉ cần thay `LikeManager.hasLikedMe` và phần gửi/nhận trong `ChatRepository`.
- Ô "xác minh danh tính" khi đăng ký hiện chỉ là cam kết của người dùng, chưa xác minh MSSV thật.

## Cấu trúc nhanh

- `SessionManager`, `LoginActivity`, `RegisterActivity`, `ChangePasswordActivity`: xác thực qua Firebase Auth.
- `data/FirebaseRepository`: Auth + Firestore (hồ sơ, báo cáo).
- `data/LikeManager`, `BlockManager`, `ChatRepository`, `CampusMatchDbHelper`: dữ liệu cục bộ, tách theo từng tài khoản.
- `utils/ImageStore`, `utils/SafetyHelper`: lưu ảnh an toàn và hộp thoại báo cáo.
- `docs/`: tài liệu đặc tả, báo cáo Word và script tạo báo cáo.
