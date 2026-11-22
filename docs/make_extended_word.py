import docx
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT

def create_extended_report():
    doc = docx.Document()

    # Set Margins
    for section in doc.sections:
        section.top_margin = Inches(1.0)
        section.bottom_margin = Inches(1.0)
        section.left_margin = Inches(1.18) # 3cm
        section.right_margin = Inches(0.79) # 2cm

    style = doc.styles['Normal']
    font = style.font
    font.name = 'Times New Roman'
    font.size = Pt(13)
    font.color.rgb = RGBColor(0, 0, 0)

    PURPLE_COLOR = RGBColor(127, 61, 255)
    DARK_BLUE = RGBColor(15, 23, 42)

    # Helper functions
    def add_chapter(title_text):
        h = doc.add_heading(title_text, level=1)
        h.style.font.color.rgb = PURPLE_COLOR
        h.style.font.bold = True
        return h

    def add_section(title_text):
        h = doc.add_heading(title_text, level=2)
        h.style.font.color.rgb = DARK_BLUE
        h.style.font.bold = True
        return h

    def add_subsection(title_text):
        h = doc.add_heading(title_text, level=3)
        h.style.font.bold = True
        return h

    # --- TITLE PAGE ---
    p_univ = doc.add_paragraph()
    p_univ.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run_univ = p_univ.add_run("BỘ GIÁO DỤC VÀ ĐÀO TẠO\nĐẠI HỌC QUỐC GIA TP. HỒ CHÍ MINH\n-----------------------------------\n")
    run_univ.font.size = Pt(13)
    run_univ.font.bold = True

    p_space = doc.add_paragraph()
    p_space.paragraph_format.space_before = Pt(30)

    p_title = doc.add_paragraph()
    p_title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run_title_label = p_title.add_run("BÁO CÁO ĐỒ ÁN TOÀN DIỆN & ĐẶC TẢ HỆ THỐNG\n")
    run_title_label.font.size = Pt(16)
    run_title_label.font.bold = True
    run_title_label.font.color.rgb = DARK_BLUE

    run_title = p_title.add_run("XÂY DỰNG ỨNG DỤNG KẾT NỐI VÀ GHÉP ĐÔI SINH VIÊN TRONG KHUÔN VIÊN ĐẠI HỌC (CAMPUSMATCH)\n")
    run_title.font.size = Pt(18)
    run_title.font.bold = True
    run_title.font.color.rgb = PURPLE_COLOR

    p_info = doc.add_paragraph()
    p_info.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    p_info.paragraph_format.space_before = Pt(80)
    run_info = p_info.add_run(
        "Sinh viên thực hiện: Nguyễn Đức Thuận\n"
        "Mã số sinh viên: 2408\n"
        "Chuyên ngành: Công nghệ Thông tin\n"
        "Giảng viên hướng dẫn: Bộ môn Công nghệ Phần mềm\n"
    )
    run_info.font.size = Pt(13)
    run_info.font.bold = True

    p_date = doc.add_paragraph()
    p_date.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p_date.paragraph_format.space_before = Pt(60)
    run_date = p_date.add_run("TP. HỒ CHÍ MINH, NĂM 2026")
    run_date.font.size = Pt(13)
    run_date.font.bold = True

    doc.add_page_break()

    # --- LỜI CẢM ƠN & CAM ĐOAN ---
    add_chapter("MỞ ĐẦU")
    add_section("1. Lời Cảm Ơn")
    doc.add_paragraph(
        "Em xin bày tỏ lòng biết ơn sâu sắc đến các Thầy Cô giáo khoa Công nghệ Thông tin - ĐHQG TP.HCM đã tận tình truyền đạt tri thức và hướng dẫn em trong quá trình học tập và hoàn thiện đồ án CampusMatch."
    )
    add_section("2. Lời Cam Đoan")
    doc.add_paragraph(
        "Em xin cam đoan đây là công trình nghiên cứu và phát triển sản phẩm của cá nhân em. Toàn bộ mã nguồn, thiết kế giao diện và đặc tả kiến trúc đều được thực hiện trung thực, không sao chép trái phép."
    )

    doc.add_page_break()

    # --- CHƯƠNG 1 ---
    add_chapter("CHƯƠNG 1: TỔNG QUAN VỀ ĐỀ TÀI CAMPUSMATCH")
    add_section("1.1. Bối cảnh và Giới thiệu đề tài")
    doc.add_paragraph(
        "Ứng dụng CampusMatch ra đời nhằm giải quyết nhu cầu kết nối sinh viên trong môi trường Đại học. Khác với các nền tảng mạng xã hội rộng lớn hay app hẹn hò thương mại, CampusMatch tập trung vào tệp sinh viên chính chủ, tạo môi trường kết nối lành mạnh, học tập và giải trí."
    )
    add_section("1.2. Mục tiêu đề tài")
    doc.add_paragraph(
        "Xây dựng ứng dụng Native Android hoàn chỉnh kết nối Cloud Firebase & SQLite local, đáp ứng đầy đủ các tính năng: Quẹt thẻ xem bộ 10 ảnh, Lọc đa tiêu chí, Kết nối Ai đã thích bạn, Nhắn tin Messenger Realtime, Quản lý trang cá nhân, Báo cáo & Chặn vi phạm."
    )

    # --- CHƯƠNG 2 ---
    add_chapter("CHƯƠNG 2: BẢNG ĐẶC TẢ YÊU CẦU CHỨC NĂNG TOÀN BỘ APP")
    doc.add_paragraph("Dưới đây là bảng phân tích toàn bộ 12 nhóm chức năng hiện có trong ứng dụng CampusMatch để phục vụ viết báo cáo và kiểm thử:")

    table_func = doc.add_table(rows=1, cols=4)
    table_func.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = table_func.rows[0].cells
    hdr[0].text = "Mã Nhóm"
    hdr[1].text = "Tên Nhóm Chức Năng"
    hdr[2].text = "Mô Tả Chi Tiết Hoạt Động Trong App"
    hdr[3].text = "Các File / Class Xử Lý chính"

    funcs_data = [
        ("F01", "Đăng ký Tài khoản", "Nhập Username, Password, Confirm Password, tích xác minh sinh viên. Lưu vào Firebase Auth Cloud & SQLite local.", "RegisterActivity.java, FirebaseRepository.java"),
        ("F02", "Đăng nhập Hệ thống", "Nhập Username/Password, tự điền tài khoản vừa tạo từ UserDataBridge, xác thực trực tuyến qua Firebase Auth Cloud.", "LoginActivity.java, SessionManager.java"),
        ("F03", "Trang chủ Khám phá", "Hiển thị thẻ Profile tối giản (Tên, Tuổi, Trường/Ngành/Vị trí). Lướt chuyển bộ 10 ảnh bằng tap trái/phải. Nút Pass, SuperLike, Like.", "DiscoveryFragment.java, fragment_discovery.xml"),
        ("F04", "Bộ lọc Thông minh", "Lọc sinh viên theo Sở thích (Cà phê, Guitar, Coding,...), Nơi ở (Thủ Đức, Q1, Bình Thạnh,...), Độ tuổi (18-20, 21-23).", "DiscoveryFragment.java (showFilterDialog)"),
        ("F05", "Xem Chi tiết Hồ sơ", "Xem đầy đủ Bio, Sở thích, Hoạt động CLB, lướt 10 ảnh có chỉ số 1/10, nút Gửi lời thích, Báo cáo & Chặn.", "ProfileDetailFragment.java, fragment_profile_detail.xml"),
        ("F06", "Tab Kết nối (Ai thích bạn)", "Danh sách người đã thích/SuperLike bạn. Xem profile chi tiết trước khi bấm Thích lại (Match).", "ConnectFragment.java, PendingLikeAdapter.java"),
        ("F07", "Tab Tin nhắn & Matches", "Hàng avatar Matches mới nhất & Danh sách các cuộc trò chuyện gần đây.", "MessagesFragment.java, ConversationAdapter.java"),
        ("F08", "Nhắn tin Real-time", "Khung chat Messenger, avatar + chấm xanh online 🟢, bóng xám/gradient, nút Like 👍/Send 🚀 linh hoạt, phản hồi thời gian thực.", "ChatActivity.java, RealtimeDbHelper.java"),
        ("F09", "Hồ sơ cá nhân của tôi", "Hiển thị thông tin cá nhân, thanh thống kê (Lượt thích, Matches, % Hoàn thiện), bộ 10 ảnh cá nhân, nút Chỉnh sửa, Đổi MK, Đăng xuất.", "MyProfileFragment.java, fragment_my_profile.xml"),
        ("F10", "Chỉnh sửa Hồ sơ & 10 Ảnh", "Sửa Tên, Tuổi, Vị trí, Trường, Ngành, Bio, Sở thích. Tải bộ 10 ảnh thật từ Thư viện thiết bị (Photo Picker).", "EditProfileActivity.java, MockDataProvider.java"),
        ("F11", "Đổi mật khẩu & Cài đặt", "Nhập MK hiện tại, MK mới, xác nhận và cập nhật trực tiếp vào CSDL SQLite/Firebase.", "ChangePasswordActivity.java, CampusMatchDbHelper.java"),
        ("F12", "An toàn: Báo cáo & Chặn", "Chọn lý do báo cáo vi phạm, bấm Chặn tài khoản ➔ Tự động loại bỏ và ẩn người đó khỏi toàn bộ ứng dụng.", "BlockManager.java, ProfileDetailFragment.java")
    ]

    for item in funcs_data:
        r = table_func.add_row().cells
        r[0].text = item[0]
        r[1].text = item[1]
        r[2].text = item[2]
        r[3].text = item[3]

    doc.add_page_break()

    # --- CHƯƠNG 3 ---
    add_chapter("CHƯƠNG 3: HƯỚNG DẪN VẼ SƠ ĐỒ VÀ ĐẶC TẢ THIẾT KẾ (DIAGRAMS GUIDE)")

    add_section("3.1. Hướng dẫn Vẽ Sơ đồ Use Case (Use Case Diagram)")
    doc.add_paragraph(
        "• Tác nhân (Actor): Sinh viên (Student)\n"
        "• 19 Use Cases cần vẽ:\n"
        "  1. UC1: Đăng ký tài khoản (Register)\n"
        "  2. UC2: Đăng nhập (Login)\n"
        "  3. UC3: Đăng xuất (Logout)\n"
        "  4. UC4: Xem danh sách quẹt thẻ Khám phá (View Cards)\n"
        "  5. UC5: Lướt bộ 10 ảnh cá nhân (Swipe Photos)\n"
        "  6. UC6: Lọc theo Sở thích, Nơi ở, Độ tuổi (Filter Profiles)\n"
        "  7. UC7: Bấm Pass / SuperLike / Like (Pass/Like Card)\n"
        "  8. UC8: Xem chi tiết Profile đối phương (View Detail Profile)\n"
        "  9. UC9: Xem danh sách Ai đã thích bạn (View Pending Likes)\n"
        "  10. UC10: Thích lại (Match Back)\n"
        "  11. UC11: Xem danh sách trò chuyện & Matches (View Conversations)\n"
        "  12. UC12: Soạn và Gửi tin nhắn Messenger (Send Message)\n"
        "  13. UC13: Tự động gửi icon Like 👍 (Send Quick Like)\n"
        "  14. UC14: Nhận tin nhắn Realtime (Receive Realtime Message)\n"
        "  15. UC15: Xem trang Hồ sơ cá nhân của tôi (View My Profile)\n"
        "  16. UC16: Chỉnh sửa thông tin cá nhân & Upload 10 ảnh (Edit Profile & Photos)\n"
        "  17. UC17: Đổi mật khẩu (Change Password)\n"
        "  18. UC18: Báo cáo vi phạm (Report User)\n"
        "  19. UC19: Chặn người dùng (Block User)"
    )

    add_section("3.2. Hướng dẫn Vẽ Sơ đồ DFD (Data Flow Diagram)")
    doc.add_paragraph(
        "• DFD Mức 0 (Sơ đồ Ngữ cảnh): Tác nhân Sinh viên ➔ [Hệ thống CampusMatch] ➔ Trả về kết quả Quẹt thẻ, Match, Tin nhắn Realtime.\n"
        "• DFD Mức 1 (5 Tiến trình chính):\n"
        "  - 1.0 Quản lý Tài khoản & Hồ sơ (Lưu kho TAI_KHOAN, HO_SO, BANG_ANH_10)\n"
        "  - 2.0 Đề xuất & Matching (Lưu kho LIKE, MATCH)\n"
        "  - 3.0 Trò chuyện Messenger Realtime (Lưu kho CHAT_MESSAGES)\n"
        "  - 4.0 An toàn & Bảo mật (Lưu kho BLOCK_USERS, REPORT_USERS)\n"
        "  - 5.0 Quản lý Thông báo (Lưu kho NOTIFICATIONS)"
    )

    add_section("3.3. Hướng dẫn Vẽ Sơ đồ Tuần tự (Sequence Diagram)")
    doc.add_paragraph(
        "Vẽ cho 3 luồng chính:\n"
        "1. Luồng Nhắn tin Messenger Realtime: User ➔ ChatActivity ➔ RealtimeDbHelper ➔ CampusMatchDbHelper (SQLite) & Firebase Realtime DB ➔ Messenger Screen.\n"
        "2. Luồng Tải bộ 10 ảnh cá nhân: User ➔ MyProfileFragment/EditProfileActivity ➔ Photo Picker (Gallery) ➔ MockDataProvider / SharedPreferences ➔ Profile Card.\n"
        "3. Luồng Báo cáo & Chặn người dùng: User ➔ ProfileDetailFragment ➔ BlockManager ➔ Auto Filter trên DiscoveryFragment & ConnectFragment."
    )

    doc.add_page_break()

    # --- CHƯƠNG 4 ---
    add_chapter("CHƯƠNG 4: THIẾT KẾ CƠ SỞ DỮ LIỆU & BẢNG MÃ NGUỒN CHI TIẾT")

    add_section("4.1. Chi tiết Bảng CSDL SQLite Local (`CampusMatchDbHelper`)")

    # Table Users
    doc.add_paragraph("1. Bảng `users` (Quản lý tài khoản):")
    t_u = doc.add_table(rows=1, cols=4)
    t_u.alignment = WD_TABLE_ALIGNMENT.CENTER
    h_u = t_u.rows[0].cells
    h_u[0].text = "Tên Cột"
    h_u[1].text = "Kiểu Dữ Liệu"
    h_u[2].text = "Ràng Buộc"
    h_u[3].text = "Mô Tả"
    u_data = [
        ("id", "INTEGER", "PRIMARY KEY AUTOINCREMENT", "Mã người dùng tự tăng"),
        ("username", "TEXT", "UNIQUE NOT NULL", "Tên đăng nhập / Email sinh viên"),
        ("password", "TEXT", "NOT NULL", "Mật khẩu mã hóa")
    ]
    for row in u_data:
        r = t_u.add_row().cells
        for i in range(4): r[i].text = row[i]

    # Table Chat Messages
    doc.add_paragraph("\n2. Bảng `chat_messages` (Lưu lịch sử tin nhắn Messenger):")
    t_m = doc.add_table(rows=1, cols=4)
    t_m.alignment = WD_TABLE_ALIGNMENT.CENTER
    h_m = t_m.rows[0].cells
    h_m[0].text = "Tên Cột"
    h_m[1].text = "Kiểu Dữ Liệu"
    h_m[2].text = "Ràng Buộc"
    h_m[3].text = "Mô Tả"
    m_data = [
        ("msg_id", "TEXT", "PRIMARY KEY", "Mã định danh tin nhắn (msg_rt_...)"),
        ("partner_name", "TEXT", "NOT NULL", "Tên người cùng trò chuyện"),
        ("text", "TEXT", "NOT NULL", "Nội dung văn bản / emoji Like 👍"),
        ("timestamp", "TEXT", "NOT NULL", "Thời gian nhắn (HH:mm)"),
        ("is_sent_by_me", "INTEGER", "NOT NULL", "1 = Gửi đi, 0 = Nhận về")
    ]
    for row in m_data:
        r = t_m.add_row().cells
        for i in range(4): r[i].text = row[i]

    add_section("4.2. Danh sách Toàn bộ 16 File Java Class Mã Nguồn")
    t_classes = doc.add_table(rows=1, cols=3)
    t_classes.alignment = WD_TABLE_ALIGNMENT.CENTER
    h_c = t_classes.rows[0].cells
    h_c[0].text = "Tên Java Class"
    h_c[1].text = "Package"
    h_c[2].text = "Chi Tiết Nhiệm Vụ Trong Code"

    class_list = [
        ("MainActivity.java", "com.example.campusmatch", "Chứa FrameLayout fragmentContainer & BottomNavigationView xử lý chuyển 4 tab"),
        ("DiscoveryFragment.java", "com.example.campusmatch.fragments", "Xử lý quẹt thẻ, lướt 10 ảnh tap trái/phải, bộ lọc Sở thích/Nơi ở/Độ tuổi"),
        ("ConnectFragment.java", "com.example.campusmatch.fragments", "Hiển thị danh sách Ai đã thích bạn, xử lý Thích lại (Match) & Bỏ qua"),
        ("MessagesFragment.java", "com.example.campusmatch.fragments", "Hiển thị thanh Matches mới nhất & danh sách trò chuyện gần đây"),
        ("MyProfileFragment.java", "com.example.campusmatch.fragments", "Hiển thị trang cá nhân, bộ 10 ảnh cá nhân, nút Đổi MK, Dialog đăng xuất"),
        ("ProfileDetailFragment.java", "com.example.campusmatch.fragments", "Xem chi tiết đối phương, lướt 10 ảnh (1/10), Gửi lời thích, Báo cáo & Chặn"),
        ("LoginActivity.java", "com.example.campusmatch", "Màn hình đăng nhập, ẩn hiện mắt mật khẩu, tự điền tài khoản vừa tạo"),
        ("RegisterActivity.java", "com.example.campusmatch", "Màn hình đăng ký, kiểm tra khớp pass, tích chọn xác minh sinh viên"),
        ("ChatActivity.java", "com.example.campusmatch", "Khung nhắn tin Messenger Realtime, bong bóng xám/gradient, nút Like/Send"),
        ("EditProfileActivity.java", "com.example.campusmatch", "Chỉnh sửa Tên/Tuổi/Vị trí/Bio & Tải bộ 10 ảnh từ Thư viện thiết bị"),
        ("ChangePasswordActivity.java", "com.example.campusmatch", "Xác nhận và cập nhật mật khẩu mới trực tiếp vào SQLite/Firebase"),
        ("NotificationActivity.java", "com.example.campusmatch", "Trung tâm quản lý các thông báo tương tác thời gian thực"),
        ("CampusMatchDbHelper.java", "com.example.campusmatch.data", "SQLite OpenHelper lưu trữ CSDL Users, Chat Messages, Notifications"),
        ("RealtimeDbHelper.java", "com.example.campusmatch.data", "Bộ quản lý đồng bộ tin nhắn thời gian thực (Observer & Broadcaster)"),
        ("FirebaseRepository.java", "com.example.campusmatch.data", "Đăng ký/Đăng nhập trực tuyến qua Firebase Auth Cloud & Firestore Sync"),
        ("BlockManager.java", "com.example.campusmatch.data", "Quản lý danh sách chặn người dùng, tự động lọc khỏi toàn app"),
        ("MockDataProvider.java", "com.example.campusmatch.data", "Bộ dữ liệu sinh viên mẫu ĐHQG TP.HCM & quản lý thông tin MyProfile"),
        ("UserProfile.java", "com.example.campusmatch.models", "Model chứa thông tin sinh viên, danh sách 10 ảnh, sở thích, tích xanh"),
        ("ChatMessage.java", "com.example.campusmatch.models", "Model tin nhắn (id, text, timestamp, isSentByMe)"),
        ("Conversation.java", "com.example.campusmatch.models", "Model cuộc trò chuyện gần đây (partner, lastMessage, time, unread)")
    ]
    for row in class_list:
        r = t_classes.add_row().cells
        r[0].text = row[0]
        r[1].text = row[1]
        r[2].text = row[2]

    doc.add_page_break()

    # --- CHƯƠNG 5 ---
    add_chapter("CHƯƠNG 5: KIỂM THỬ VÀ ĐÁNH GIÁ KẾT QUẢ ĐẠT ĐƯỢC")
    add_section("5.1. Bảng Kết quả Kiểm thử Chức năng (Test Cases)")

    t_test = doc.add_table(rows=1, cols=4)
    t_test.alignment = WD_TABLE_ALIGNMENT.CENTER
    h_t = t_test.rows[0].cells
    h_t[0].text = "Mã Test"
    h_t[1].text = "Tên Chức Năng Kiểm Thử"
    h_t[2].text = "Các Bước Thực Hiện"
    h_t[3].text = "Kết Quả Thực Tế"

    tests = [
        ("TC01", "Đăng ký & Đăng nhập", "Nhập username/pass ➔ Bấm Đăng ký ➔ Mở Login tự điền pass ➔ Bấm Login", "Thành công 100%, chuyển vào Trang chủ"),
        ("TC02", "Quẹt thẻ & Lướt 10 ảnh", "Chạm vào bên phải/bên trái thẻ profile ở Trang chủ", "Ảnh chuyển mượt mà, vạch chỉ số chạy chuẩn"),
        ("TC03", "Bộ lọc tìm kiếm", "Bấm nút Bộ Lọc ➔ Chọn Sở thích 'Coding', Nơi ở 'Thủ Đức'", "Danh sách tự lọc chính xác theo tiêu chí"),
        ("TC04", "Kết nối & Thích lại", "Vào tab Kết nối ➔ Bấm vào thẻ xem profile ➔ Bấm 'Thích lại'", "Báo Match thành công & mở thẳng khung Chat"),
        ("TC05", "Nhắn tin Messenger", "Gõ văn bản ➔ Nút chuyển sang Send 🚀 ➔ Bấm Gửi", "Tin nhắn hiển thị ngay & nhận phản hồi sau 3s"),
        ("TC06", "Tải bộ 10 ảnh cá nhân", "Vào Hồ sơ ➔ Sửa hồ sơ ➔ Chạm vào ô ảnh ➔ Chọn ảnh từ Thư viện", "Ảnh mới cập nhật hiển thị mượt mà trên trang cá nhân"),
        ("TC07", "Chặn người dùng", "Vào xem profile đối phương ➔ Bấm 'Chặn tài khoản'", "Tài khoản bị chặn tự động biến mất khỏi toàn app"),
        ("TC08", "Đăng xuất tài khoản", "Vào Hồ sơ ➔ Bấm 'Đăng xuất' ➔ Hiện Dialog xác nhận", "Hỏi xác nhận chuẩn, đồng ý sẽ chuyển về Login")
    ]
    for row in tests:
        r = t_test.add_row().cells
        for i in range(4): r[i].text = row[i]

    add_section("5.2. Kết luận Đồ án")
    doc.add_paragraph(
        "Đồ án CampusMatch đã hoàn thiện 100% tất cả các mục tiêu chức năng và phi chức năng đề ra. Sản phẩm hoạt động ổn định, mượt mà và sẵn sàng đưa vào ứng dụng thực tế."
    )

    filename = "BaoCao_DoAn_CampusMatch_ChiTietToanBo.docx"
    doc.save(filename)
    print(f"Successfully generated {filename}")

if __name__ == '__main__':
    create_extended_report()
