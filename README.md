# AI Gartic Painter (Android MVP)

Ứng dụng Android chọn ảnh rồi chuyển ảnh thành các nét biên và dùng Android AccessibilityService để vẽ trực tiếp lên màn hình ứng dụng đang mở.

## Tình trạng
Đây là bản MVP/source project, chưa phải APK đã biên dịch và chưa được kiểm thử trên thiết bị thực tế.

## Cách mở
1. Giải nén ZIP.
2. Mở thư mục `AIGarticPainter` bằng Android Studio (bản hỗ trợ Android Gradle Plugin 8.7.3).
3. Chờ Gradle Sync, sau đó Build > Build APK(s).
4. Cài APK lên điện thoại Android.

## Cách dùng
1. Mở AI Gartic Painter và chọn ảnh.
2. Nhấn **Bật quyền vẽ trên màn hình**; trong Accessibility bật dịch vụ AI Gartic Painter.
3. Mở Gartic Phone và vào màn hình vẽ.
4. Xác định vùng canvas theo tọa độ pixel của màn hình, nhập X, Y, rộng, cao trong app.
5. Quay lại app, nhấn bắt đầu. Có thể nhấn Dừng để ngắt.

## Lưu ý quan trọng
- Android yêu cầu người dùng tự bật quyền Trợ năng. Quyền này cho phép app thực hiện thao tác chạm/vẽ; chỉ bật cho ứng dụng bạn tin tưởng.
- Tọa độ mặc định chỉ là giá trị thử nghiệm. Cần căn chỉnh theo kích thước/độ phân giải và vị trí canvas trên thiết bị.
- Bộ xử lý ảnh hiện tại trích xuất cạnh bằng Sobel và tạo nét ngang; ảnh có nền đơn giản, tương phản tốt sẽ cho kết quả tốt hơn. Đây chưa phải bộ vector hóa hoàn chỉnh.
- Dịch vụ chỉ vẽ khi bạn nhấn nút bắt đầu; không tự động điều khiển trò chơi hoặc gửi dữ liệu.
