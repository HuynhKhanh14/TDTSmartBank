# TDT SmartBank — Ứng dụng Ngân hàng Di động (Android Studio)

**Môn học:** Mobile Apps Development — Đại học Tôn Đức Thắng (Khoa Công nghệ Thông tin)  
**Package:** `com.tdtu.smartbank`  
**Ngôn ngữ giao diện:** Song ngữ **Tiếng Việt (VI)** & **English (EN)**  
**Công nghệ sử dụng:** Kotlin, Jetpack Compose (Material 3), Room SQLite, Firebase Firestore, CameraX (eKYC), OSMDroid + FusedLocationProvider (Dẫn đường Dijkstra), OkHttp + Google Gemini AI Chatbot.

---

## 1. Hướng dẫn cài đặt và chạy ứng dụng trên Android Studio

### Yêu cầu môi trường
* **Android Studio:** Ladybug / Meerkat hoặc mới hơn.
* **JDK:** Java 17 (được cài sẵn trong Android Studio).
* **Android SDK:** Compile SDK 35, hỗ trợ thiết bị từ **Android 8.0 (API 26)** trở lên.

### Các bước chạy code
1. **Tải mã nguồn:** Clone repository này hoặc giải nén file `TDTSmartBank_Final_Project.zip`.
2. **Mở project:** Mở **Android Studio** -> chọn **File -> Open...** -> trỏ tới thư mục **`Final Project`** (thư mục chứa file `settings.gradle.kts`).
3. **Đồng bộ Gradle:** Chờ Android Studio tự động tải thư viện qua `gradle/libs.versions.toml` và sync thành công.  
   *(Kiểm tra JDK 17 tại: **File -> Settings -> Build, Execution, Deployment -> Build Tools -> Gradle -> Gradle JDK**).*
4. ***(Tùy chọn) Cấu hình Gemini AI Chatbot trực tuyến:***  
   Mở file `gradle.properties` và thêm dòng sau (không commit API key thật lên GitHub):
   ```properties
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
   *(Nếu bỏ qua bước này, AI Chatbot vẫn hoạt động bình thường ở chế độ ngoại tuyến thông minh).*
5. ***(Tùy chọn) Kết nối Firebase Firestore Cloud:***  
   Tải file `google-services.json` từ Firebase Console đặt vào `Final Project/app/google-services.json`, sau đó bỏ chú thích dòng `// id("com.google.gms.google-services")` trong `app/build.gradle.kts`.
6. **Tạo máy ảo (Emulator) và chạy app:**
   * Vào **Tools -> Device Manager -> Create Virtual Device** (chọn **Pixel 7 / Pixel 8**, System Image **API 34** hoặc **API 35**).
   * Bấm nút **Run 'app'** (biểu tượng tam giác xanh hoặc phím tắt **`Shift + F10`**) để cài đặt và khởi chạy ứng dụng.

---

## 2. Danh sách Tài khoản (Tên đăng nhập & Mật khẩu)

Tất cả tài khoản dưới đây được khởi tạo sẵn tự động trong cơ sở dữ liệu **Room SQLite** ngay lần đầu mở ứng dụng:

### A. Tài khoản Nhân viên Ngân hàng (`OFFICER`)

| Họ và tên | Email đăng nhập | Mật khẩu | Trạng thái eKYC | Quyền hạn |
| :--- | :--- | :--- | :--- | :--- |
| **Huỳnh Duy Khánh** | `khanh.officer@tdtu.edu.vn` | `officer123` | Đã xác thực | Tạo khách hàng & tài khoản, sửa thông tin khách hàng, hỗ trợ quét eKYC, chỉnh lãi suất Tiết kiệm |
| **Le Thi Thu Ha** | `officer@tdtu.edu.vn` | `officer123` | Đã xác thực | Đầy đủ quyền Cổng Nhân viên Ngân hàng |

### B. Tài khoản Khách hàng (`CUSTOMER`)

| Họ và tên | Email đăng nhập | Mật khẩu | Trạng thái eKYC | Thông tin tài khoản đi kèm |
| :--- | :--- | :--- | :--- | :--- |
| **Nguyen Minh Khanh** | `customer@tdtu.edu.vn` | `123456` | Đã xác thực | • **Checking (`1029384756`):** `48.500.000 VND`<br>• **Saving (`2029384756`):** `180.000.000 VND` (`6.2%/năm`)<br>• **Mortgage (`3029384756`):** Dư nợ `945.000.000 VND` (`7.8%/năm`, `180` tháng) |
| **Tran Hoang Nam** | `nam.tran@tdtu.edu.vn` | `123456` | Chưa xác thực *(dùng test eKYC)* | • **Checking (`1099887766`):** `22.300.000 VND` |

### C. Tạo tài khoản mới
* **Khách hàng tự đăng ký:** Tại màn hình Đăng nhập chọn tab **Đăng ký** -> nhập thông tin cá nhân, Email và Mật khẩu tự chọn (hệ thống tự cấp sẵn `5.000.000 VND` tài khoản Thanh toán và `10.000.000 VND` tài khoản Tiết kiệm).
* **Nhân viên tạo hộ khách hàng:** Đăng nhập bằng tài khoản Nhân viên -> điền biểu mẫu **Tạo Khách hàng & Tài khoản mới** -> khách hàng vừa tạo đăng nhập bằng **Email đã nhập** và mật khẩu mặc định là **`123456`**.

---

## 3. Hướng dẫn kiểm thử nhanh các chức năng chính

1. **Chuyển đổi ngôn ngữ (VI / EN):** Bấm nút **`EN` / `VI`** ở màn hình Đăng nhập, Trang chủ Khách hàng hoặc Cổng Nhân viên để chuyển ngôn ngữ toàn ứng dụng.
2. **Xác thực eKYC (CameraX) & 2FA OTP:**
   * Đăng nhập `nam.tran@tdtu.edu.vn` / `123456` -> bấm nút **`eKYC`** tại Trang chủ (hoặc chuyển khoản `>= 10.000.000 VND`) để mở camera trước chụp khuôn mặt xác thực.
   * Mọi giao dịch đều yêu cầu nhập **mã OTP 6 chữ số** hiển thị trong hộp thoại xác thực 2 lớp trước khi lưu vào database.
3. **Quản lý Tài khoản (Checking / Saving / Mortgage):** Xem số dư, tiền lãi Saving hàng tháng, chuyển đổi kỳ trả góp Mortgage (*Hàng tháng* / *Mỗi 2 tuần*), nạp/rút tiền, chuyển khoản nội bộ & liên ngân hàng (`Vietcombank`, `BIDV`, `OCB`) qua `TDT Core`, `VNPay QR` hoặc `Stripe`.
4. **Tiện ích:** Thanh toán hóa đơn điện **EVN HCMC**, nước **SAWACO**, nạp tiền điện thoại, đặt vé máy bay, vé phim, khách sạn và thanh toán TMĐT.
5. **Bản đồ & Đường đi bộ ngắn nhất:** Tab **Chi nhánh** định vị GPS và vẽ lộ trình đi bộ ngắn nhất (Dijkstra + Haversine) trên bản đồ **OSMDroid** tới chi nhánh TDT SmartBank gần nhất ở Quận 7.
6. **AI Chatbot:** Tab **Trợ lý AI** trả lời câu hỏi tài chính kèm nút **Deep-link** điều hướng thẳng tới Nạp điện thoại, Hóa đơn tháng, Lịch sử giao dịch hoặc Bản đồ chi nhánh.

---

## 4. Tài liệu báo cáo kèm theo
* [`FINAL_PROJECT_REPORT.md`](./FINAL_PROJECT_REPORT.md): Bài báo cáo đồ án hoàn chỉnh (Use Case, ERD, Class Diagram, Solution Architecture, Sequence Diagram, UI & Test Cases).
* [`PROJECT_REPORT_GUIDE.md`](./PROJECT_REPORT_GUIDE.md): Ghi chú nhanh sơ đồ kiến trúc.
