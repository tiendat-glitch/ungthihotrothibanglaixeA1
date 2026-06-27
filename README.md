# Ứng dụng hỗ trợ ôn thi bằng lái xe máy hạng A1

## 1. Giới thiệu đề tài
Dự án được xây dựng nhằm mục đích giúp người dùng ôn tập và thi thử bằng lái xe máy hạng A1 một cách hiệu quả, tiện lợi ngay trên điện thoại di động. Thay vì sử dụng sách vở truyền thống, ứng dụng cung cấp bộ câu hỏi mới nhất, hình ảnh biển báo rõ nét và các mẹo ghi nhớ nhanh giúp tỷ lệ đậu cao hơn.

**Mục tiêu:**
- Hệ thống hóa bộ câu hỏi ôn tập theo chuẩn của Bộ Giao thông Vận tải.
- Cung cấp tính năng thi thử với cấu trúc đề thi sát với thực tế.
- Tra cứu biển báo giao thông và các mẹo làm bài nhanh.
- Lưu trữ và nhắc lại các câu hỏi người dùng thường xuyên làm sai.

---

## 2. Quy trình thực hiện (Pipeline)
Để hoàn thiện ứng dụng, nhóm đã triển khai theo quy trình từ dữ liệu đến sản phẩm cuối cùng:

*   **Tiền xử lý (Preprocessing):** 
    - Thu thập bộ đề 250 câu hỏi A1 từ các nguồn tài liệu chính thống.
    - Chuyển đổi dữ liệu sang định dạng Excel để chuẩn hóa nội dung.
    - Xuất dữ liệu sang CSV và sử dụng **DB Browser for SQLite** để tạo cấu trúc bảng, index, giúp tối ưu hóa việc truy vấn offline trên thiết bị di động.
*   **Logic Hệ thống (Development/Logic):** 
    - Xây dựng thuật toán sinh đề thi ngẫu nhiên nhưng vẫn đảm bảo cấu trúc: bao gồm câu hỏi điểm liệt, câu hỏi quy tắc, biển báo và sa hình.
    - Phân loại câu hỏi theo từng chương để người dùng dễ dàng ôn tập theo từng chủ đề.
*   **Đánh giá (Evaluate):** Thực hiện kiểm thử (Manual Testing) trên nhiều kịch bản thi khác nhau. Kiểm tra tính chính xác của logic tính điểm (Ví dụ: Đạt 21/25 câu nhưng sai câu điểm liệt vẫn tính là trượt).
*   **Triển khai (Inference/Running):** Đóng gói ứng dụng và vận hành trên môi trường Android, đảm bảo hiệu năng mượt mà và giao diện tương thích với nhiều kích thước màn hình.

---

## 3. Công nghệ và Mô hình sử dụng
Thay vì tập trung vào các mô hình toán học phức tạp, dự án chú trọng vào tính thực tiễn và trải nghiệm người dùng trên thiết bị di động (Mobile-First):

*   **Ngôn ngữ lập trình:** Java (Android SDK).
*   **Cấu trúc dữ liệu:** Sử dụng mô hình **MVC (Model-View-Controller)** giúp tách biệt giữa dữ liệu (SQLite), giao diện (XML) và logic xử lý (Activities/Adapters).
*   **Cơ sở dữ liệu:** SQLite - Cho phép truy xuất dữ liệu cực nhanh mà không cần kết nối Internet.
*   **Giao diện (UI/UX):** 
    - Material Design: Sử dụng `CardView`, `TabLayout`, `ListView` để tạo cảm giác hiện đại.
    - Custom components: `item_result_circle` để hiển thị kết quả thi trực quan.

**Lý do chọn:** Java và SQLite là bộ đôi kinh điển trong lập trình Android, đảm bảo sự ổn định cao và dễ dàng bảo trì, mở rộng tính năng về sau.

---

## 4. Kết quả đạt được
- Ứng dụng chạy ổn định trên các thiết bị Android từ SDK 24 (Android 7.0) trở lên.
- Giao diện trực quan, dễ sử dụng cho mọi đối tượng.
- Tính năng thi thử có thời gian đếm ngược, tạo áp lực như thi thật.
- Có mục thống kê câu sai, câu điểm liệt và Top 50 câu hỏi quan trọng giúp người dùng tập trung ôn tập hiệu quả.

---

## 5. Hướng dẫn cài đặt và chạy ứng dụng

### Yêu cầu môi trường
- Android Studio Ladybug hoặc phiên bản mới hơn.
- Java Development Kit (JDK) 11.
- Máy ảo Android (Emulator) hoặc thiết bị thật chạy Android 7.0 trở lên.

### Các bước thực hiện
1.  **Clone dự án:** Tải mã nguồn về máy.
2.  **Chuẩn bị dữ liệu:** Xem hướng dẫn chi tiết tại thư mục `data/HUONG_DAN_TAI_DATA.md`. Đảm bảo file database đã nằm trong `app/src/main/assets/`.
3.  **Mở dự án:** Khởi động Android Studio và chọn `Open` đến thư mục dự án.
4.  **Gradle Sync:** Đợi Android Studio đồng bộ hóa các thư viện (mất khoảng 1-2 phút).
5.  **Chạy ứng dụng:** Nhấn nút **Run** (biểu tượng Play màu xanh) trên thanh công cụ.

---

## 6. Cấu trúc thư mục chính
```text
app/
├── src/main/
│   ├── java/com/example/ungdunghotrothibanglaixea1/
│   │   ├── database/    # Xử lý truy vấn SQLite
│   │   ├── models/      # Các lớp đối tượng
│   │   └── ui/          # Activities và Adapters
│   ├── res/             # Tài nguyên (Layout, hình ảnh, màu sắc)
│   └── assets/          # Chứa file gplx_database.db
data/                    # Chứa hướng dẫn và dữ liệu thô (Preprocessing)
requirements.txt         # Thư viện hỗ trợ xử lý dữ liệu
.gitignore               # Các file không cần đưa lên Git
```

---

## 7. Tác giả
Dự án được thực hiện bởi:
*   **Vũ Tiến Đạt** - MSSV: 10122121 - Lớp: 12523W2
*   **Bùi Đăng Đạt** - MSSV: 10123080 - Lớp: 12523W2

---
*Dự án phục vụ mục đích học tập và hiểu rõ về tạo ra app Mobile, ngôn ngữ lập trình Java.*
