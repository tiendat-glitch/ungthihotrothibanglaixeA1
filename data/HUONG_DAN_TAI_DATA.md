# Hướng dẫn chuẩn bị dữ liệu

Thư mục này dùng để lưu trữ các file dữ liệu thô và tài nguyên đầu vào trước khi đưa vào ứng dụng.

### 1. Cấu trúc dữ liệu
- File database chính: `gplx_database.db` (đã được copy vào `app/src/main/assets/`).
- Hình ảnh biển báo: Các file `.png` hoặc `.jpg` tương ứng với mã biển báo.

### 2. Quy trình trích xuất và chuyển đổi dữ liệu
Dữ liệu được chuẩn bị thông qua các bước sau để đảm bảo tính cấu trúc:
1. **Thu thập**: Lấy bộ đề 250 câu hỏi từ các nguồn tài liệu ôn tập GPLX A1.
2. **Số hóa (Excel)**: Nhập dữ liệu vào Excel với các cột tương ứng: `question`, `option_a`, `option_b`, `option_c`, `option_d`, `answer`, `is_diem_liet`, `category`, `image_name`.
3. **Chuyển đổi (CSV)**: Xuất file Excel sang định dạng `.csv` (UTF-8) để tránh lỗi font tiếng Việt.
4. **Đóng gói (SQLite)**: Sử dụng công cụ **DB Browser for SQLite** để import file CSV vào bảng `gplx`, sau đó xuất ra file `gplx_database.db`.

### 3. Cách cập nhật vào ứng dụng
1. Đảm bảo file database mới có cấu trúc bảng trùng khớp với schema trong `QuestionAccess.java`.
2. Copy file `gplx_database.db` vào thư mục `app/src/main/assets/`.
3. Gỡ cài đặt ứng dụng cũ và chạy lại để Android Studio nạp database mới nhất.

*Lưu ý: Không thay đổi tên file database trừ khi bạn cập nhật code trong DatabaseHelper.java.*
