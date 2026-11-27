# BÁO CÁO ĐỒ ÁN MÔN HỌC: MOBILE APPS DEVELOPMENT

**Trường:** Đại học Tôn Đức Thắng (Ton Duc Thang University)  
**Khoa:** Công nghệ Thông tin (Faculty of Information Technology)  
**Tên ứng dụng:** **TDT SmartBank** (`com.tdtu.smartbank`)  
**Nền tảng:** Android (Kotlin, Jetpack Compose, Material 3, Room SQLite, Firebase Firestore)  
**Thành viên thực hiện:** *(Điền Họ tên & MSSV của 2–3 thành viên trong nhóm)*  
**Giảng viên hướng dẫn:** *(Điền tên Giảng viên)*

---

## MỤC LỤC
1. [Chương 1: Tổng quan đề tài & Yêu cầu nghiệp vụ](#chương-1-tổng-quan-đề-tài--yêu-cầu-nghiệp-vụ)
2. [Chương 2: Phân tích và Thiết kế hệ thống (Analysis and Design)](#chương-2-phân-tích-và-thiết-kế-hệ-thống-analysis-and-design)
3. [Chương 3: Hiện thực hệ thống (Implementation)](#chương-3-hiện-thực-hệ-thống-implementation)
4. [Chương 4: Giao diện người dùng và Chức năng (User Interface)](#chương-4-giao-diện-người-dùng-và-chức-năng-user-interface)
5. [Chương 5: Kiểm thử, Đóng gói Google Play & Kịch bản Demo](#chương-5-kiểm-thử-đóng-gói-google-play--kịch-bản-demo)
6. [Chương 6: Kết luận và Hướng phát triển](#chương-6-kết-luận-và-hướng-phát-triển)
7. [Chương 7: Tài liệu tham khảo (References)](#chương-7-tài-liệu-tham-khảo-references)

---

## CHƯƠNG 1: TỔNG QUAN ĐỀ TÀI & YÊU CẦU NGHIỆP VỤ

### 1.1. Đặt vấn đề và mục tiêu
Trong bối cảnh chuyển đổi số ngành tài chính – ngân hàng (Công nghệ 4.0), khách hàng cần một ứng dụng ngân hàng di động (**Mobile Banking**) cho phép thực hiện mọi giao dịch tài chính mọi lúc, mọi nơi mà không cần đến quầy giao dịch hay cây ATM. Lấy cảm hứng từ các ngân hàng lớn tại Việt Nam (Vietcombank, BIDV, OCB), nhóm đã xây dựng ứng dụng **TDT SmartBank** dành cho hệ điều hành Android với giao diện song ngữ **Tiếng Việt / Tiếng Anh**.

### 1.2. Bảng đối chiếu đáp ứng Yêu cầu nghiệp vụ (Business Requirements)

| STT | Yêu cầu từ đề bài | Giải pháp hiện thực trong TDT SmartBank |
| :-: | :--- | :--- |
| **1** | **User Profiles** (Phân quyền Customer & Officer) | Phân tách rõ `UserRole.CUSTOMER` và `UserRole.OFFICER` với giao diện riêng biệt (`CustomerHomeScreen` vs `OfficerDashboardScreen`). Nhân viên có quyền tạo tài khoản mới cho khách hàng, sửa thông tin khách, hỗ trợ quét eKYC và điều chỉnh lãi suất tiết kiệm. Khách hàng tự xem và cập nhật hồ sơ cá nhân. |
| **2** | **Security Requirements** (Login, eKYC khuôn mặt, 2FA OTP) | Màn hình đăng nhập mã hóa mật khẩu `SHA-256`; tích hợp **CameraX** chụp khuôn mặt **eKYC** (`EkycFaceCaptureDialog`); giao dịch giá trị cao `>= 10.000.000 VNĐ` bắt buộc đã xác thực eKYC; mọi giao dịch đều phải xác thực **OTP 6 chữ số (2FA)** (`TwoFactorOtpDialog`) trước khi ghi vào cơ sở dữ liệu. |
| **3** | **Account Management** (Checking, Saving, Mortgage) | Thiết kế 3 dạng hiển thị chuyên biệt cho 3 loại tài khoản: **Thanh toán (Checking)**, **Tiết kiệm (Saving)** tính lãi suất năm & tiền lãi hàng tháng, **Vay thế chấp (Mortgage)** cho phép chuyển đổi kỳ trả góp **Hàng tháng (Monthly)** hoặc **Mỗi 2 tuần (Bi-weekly)**; hỗ trợ Nạp/Rút tiền và Lịch sử giao dịch. |
| **4** | **Transaction Management** (Nội bộ, Liên ngân hàng, Cổng thanh toán) | Kiểm tra số dư, OTP và điều kiện eKYC trong `BankRepository` trước khi lưu vào Room SQLite & đồng bộ Firestore. Hỗ trợ chuyển khoản nội bộ (`TDT SmartBank`), liên ngân hàng (`Vietcombank`, `BIDV`, `OCB`) và chọn cổng thanh toán `TDT Core` / `VNPay QR` / `Stripe`. |
| **5** | **Utilities** (Hóa đơn, Nạp ĐT, Vé & TMĐT) | Thanh toán hóa đơn điện **EVN** & nước **SAWACO**, nạp tiền điện thoại (`Viettel`, `Mobifone`, `Vinaphone`), đặt **vé máy bay**, **vé xem phim**, **khách sạn** và thanh toán đơn hàng **TMĐT**. |
| **6** | **Navigation** (Định vị GPS & Đường đi bộ ngắn nhất) | Định vị người dùng qua `FusedLocationProviderClient`, hiển thị bản đồ **OSMDroid (OpenStreetMap)** với các chi nhánh ngân hàng lân cận tại Quận 7 (TP.HCM) và dùng thuật toán **Dijkstra + Haversine** (`WalkingRouter`) vẽ đường đi bộ ngắn nhất. |
| **7** | **AI Chatbot** (Trợ lý ảo thông minh & Deep-link) | Tích hợp **Google Gemini AI** qua `GeminiChatService` (có chế độ dự phòng ngoại tuyến thông minh) trả lời câu hỏi tài chính kèm các nút điều hướng nhanh (**Deep-link**) tới Nạp điện thoại, Hóa đơn, Lịch sử giao dịch tháng, Chuyển tiền và Chi nhánh gần nhất. |

---

## CHƯƠNG 2: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG (ANALYSIS AND DESIGN)

### 2.1. Các nguyên lý, mẫu thiết kế và thực hành kỹ thuật áp dụng
1. **Kiến trúc MVVM (Model – View – ViewModel) kết hợp Repository Pattern:**
   * **View (`ui/screens/*`):** Xây dựng hoàn toàn bằng **Jetpack Compose** theo mô hình *Declarative UI*, không chứa logic nghiệp vụ hay truy vấn cơ sở dữ liệu trực tiếp.
   * **ViewModel (`BankViewModel`):** Quản lý trạng thái giao diện thông qua `StateFlow`, xử lý coroutines bất đồng bộ với `viewModelScope` và điều phối luồng xác thực 2FA/eKYC.
   * **Repository (`BankRepository`):** Đóng vai trò *Single Source of Truth*, kết nối giữa cơ sở dữ liệu cục bộ (**Room SQLite**) và dịch vụ đám mây (**Firebase Firestore**).
2. **Nguyên lý SOLID:**
   * **Single Responsibility Principle (SRP):** Tách riêng từng module độc lập: `WalkingRouter.kt` chỉ tính toán đường đi bộ ngắn nhất, `SecurityUtils.kt` chỉ xử lý băm SHA-256, sinh OTP và kiểm tra ngưỡng eKYC, `GeminiChatService.kt` chỉ giao tiếp AI.
   * **Dependency Inversion Principle (DIP):** `BankViewModel` phụ thuộc vào tầng trừu tượng `BankRepository` thay vì phụ thuộc trực tiếp vào câu lệnh SQL thô.
3. **Luồng dữ liệu đơn hướng & Phản ứng (Unidirectional Data Flow & Reactive Streams):**
   * Dữ liệu từ Room DAO trả về `Flow<List<...>>`, được chuyển thành `StateFlow` tại ViewModel để giao diện Compose tự động cập nhật số dư và lịch sử giao dịch ngay lập tức khi có biến động.

---

### 2.2. Sơ đồ Use Case (Use Case Diagram)

```mermaid
flowchart LR
    Customer(["Khách hàng<br/>(Bank Customer)"])
    Officer(["Nhân viên ngân hàng<br/>(Bank Officer)"])
    Gemini(["Hệ thống AI<br/>(Gemini API)"])

    subgraph TDT_SmartBank ["Hệ thống TDT SmartBank"]
        UC1["Đăng nhập & Chuyển ngôn ngữ EN/VI"]
        UC2["Xác thực khuôn mặt eKYC (CameraX)"]
        UC3["Xác thực giao dịch bằng 2FA OTP"]
        UC4["Xem & Sửa hồ sơ cá nhân"]
        UC5["Quản lý Tài khoản (Checking / Saving / Mortgage)"]
        UC6["Nạp tiền / Rút tiền"]
        UC7["Chuyển khoản Nội bộ & Liên ngân hàng<br/>(VNPay / Stripe)"]
        UC8["Thanh toán Tiện ích<br/>(Điện EVN, Nước SAWACO, Nạp ĐT, Vé, TMĐT)"]
        UC9["Tìm chi nhánh & Dẫn đường đi bộ ngắn nhất"]
        UC10["Hỏi đáp Trợ lý AI Chatbot & Deep-link"]

        UC11["Tạo khách hàng & Tài khoản ban đầu"]
        UC12["Chỉnh sửa thông tin khách hàng"]
        UC13["Hỗ trợ chụp/xác thực eKYC cho khách"]
        UC14["Cập nhật lãi suất Saving theo chính sách"]
    end

    Customer --> UC1
    Customer --> UC2
    Customer --> UC4
    Customer --> UC5
    Customer --> UC6
    Customer --> UC7
    Customer --> UC8
    Customer --> UC9
    Customer --> UC10

    UC6 -.->|"&lt;&lt;include&gt;&gt;"| UC3
    UC7 -.->|"&lt;&lt;include&gt;&gt;"| UC3
    UC8 -.->|"&lt;&lt;include&gt;&gt;"| UC3
    UC7 -.->|"&lt;&lt;extend&gt;&gt; >= 10tr VND"| UC2

    UC10 --> Gemini

    Officer --> UC1
    Officer --> UC11
    Officer --> UC12
    Officer --> UC13
    Officer --> UC14
```

---

### 2.3. Sơ đồ thực thể kết hợp Cơ sở dữ liệu (ERD)

Cơ sở dữ liệu cục bộ sử dụng **Room SQLite (`tdt_smartbank.db`)** gồm 5 bảng chính và được đồng bộ thời gian thực lên **Firebase Cloud Firestore** thông qua `FirebaseSyncService`:

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : "owns (1..N)"
    USERS ||--o{ UTILITY_BILLS : "receives (1..N)"
    ACCOUNTS ||--o{ TRANSACTIONS : "records (1..N)"

    USERS {
        long id PK
        string fullName
        string email UK
        string phone
        string nationalId
        string address
        string passwordHash
        UserRole role
        string ekycFacePath
        boolean ekycVerified
    }

    ACCOUNTS {
        long id PK
        long userId FK
        string accountNumber UK
        AccountType type
        double balanceVnd
        double annualProfitRatePercent
        double mortgagePrincipalVnd
        double mortgageRemainingVnd
        int mortgageTermMonths
        MortgageSchedule mortgageSchedule
        long createdAt
    }

    TRANSACTIONS {
        long id PK
        long accountId FK
        string referenceCode
        TransactionType type
        double amountVnd
        string counterpartyName
        string counterpartyBank
        string counterpartyAccount
        PaymentGateway gateway
        string description
        boolean otpVerified
        boolean ekycVerified
        long timestamp
    }

    BANK_BRANCHES {
        long id PK
        string name
        string address
        double latitude
        double longitude
        string openHours
        string phone
        boolean hasAtm247
    }

    UTILITY_BILLS {
        long id PK
        long userId FK
        string provider
        string customerCode
        string category
        double amountVnd
        string billingPeriod
        boolean isPaid
    }
```

---

### 2.4. Sơ đồ lớp (Class Diagram)

```mermaid
classDiagram
    class BankViewModel {
        -BankRepository repository
        -GeminiChatService geminiService
        +StateFlow~UserEntity?~ currentUser
        +StateFlow~AppLanguage~ language
        +StateFlow~List~BankAccountEntity~~ accounts
        +StateFlow~List~TransactionEntity~~ transactions
        +StateFlow~WalkingRouteResult?~ walkingRoute
        +StateFlow~PendingTwoFactorAction?~ pending2fa
        +login(email, password)
        +registerEkycFace(facePath)
        +requestTransfer(...)
        +requestDepositOrWithdraw(...)
        +requestBillPayment(bill)
        +updateLocation(lat, lon)
        +sendAiMessage(prompt)
        +officerCreateCustomer(...)
        +officerUpdateSavingRate(...)
    }

    class BankRepository {
        -BankDao dao
        -FirebaseSyncService firebaseSync
        +login(email, password) Result~UserEntity~
        +updateUserProfile(user)
        +saveEkycFace(userId, faceFilePath)
        +createCustomerWithInitialAccounts(...)
        +depositOrWithdraw(...) Result~TransactionEntity~
        +transferMoney(...) Result~TransactionEntity~
        +payUtilityBill(...) Result~TransactionEntity~
        +payLifestyleOrTopUp(...) Result~TransactionEntity~
        +updateSavingRatesForCustomer(...)
    }

    class BankDao {
        <<interface>>
        +getUserByEmail(email) UserEntity?
        +observeAccountsForUser(userId) Flow
        +observeTransactionsForUser(userId) Flow
        +observeBillsForUser(userId) Flow
        +observeBranches() Flow
        +insertTransaction(tx) long
        +updateAccount(account)
    }

    class FirebaseSyncService {
        -FirebaseFirestore? firestore
        +syncUserProfile(user)
        +syncAccount(account)
        +syncTransaction(tx)
        +syncBill(bill)
    }

    class GeminiChatService {
        -OkHttpClient client
        +sendMessage(prompt, checking, saving, lang) AiChatMessage
        -detectActionLinks(prompt) List~ChatActionRoute~
        -buildOfflineGuidance(...) String
    }

    class WalkingRouter {
        <<object>>
        +haversineMeters(lat1, lon1, lat2, lon2) Double
        +findShortestWalkingPath(userLat, userLon, branches) WalkingRouteResult?
    }

    class SecurityUtils {
        <<object>>
        +HIGH_VALUE_EKYC_THRESHOLD_VND : Double = 10000000.0
        +sha256(input) String
        +generateOtp6() String
        +requiresEkycForAmount(amountVnd) Boolean
    }

    BankViewModel --> BankRepository
    BankViewModel --> GeminiChatService
    BankViewModel ..> WalkingRouter
    BankRepository --> BankDao
    BankRepository --> FirebaseSyncService
    BankRepository ..> SecurityUtils
```

---

### 2.5. Sơ đồ giải pháp thành phần & Hạ tầng (Solution & Component Architecture)

```mermaid
flowchart TB
    subgraph Client ["Android Mobile App (com.tdtu.smartbank)"]
        UI["Presentation Layer<br/>Jetpack Compose Screens + Bilingual AppLocale (EN/VI)"]
        VM["Domain / State Layer<br/>BankViewModel (StateFlow + Coroutines)"]
        SEC["Security & Hardware<br/>CameraX (eKYC) + 2FA OTP + SecurityUtils"]
        LOC["Location & Routing<br/>FusedLocationProvider + OSMDroid + Dijkstra WalkingRouter"]
        REPO["Data Layer<br/>BankRepository"]
        ROOM["Local Persistence<br/>Room SQLite (AppDatabase)"]
    end

    subgraph Cloud ["External Services & Cloud"]
        FB["Google Firebase<br/>Cloud Firestore + Firebase Auth"]
        GEMINI["Google Gemini API<br/>(generativelanguage.googleapis.com)"]
        OSM["OpenStreetMap Tile Server<br/>(MAPNIK)"]
        PAY["Payment Gateways<br/>VNPay QR / Stripe Card"]
    end

    UI <--> VM
    UI --> SEC
    UI --> LOC
    VM <--> REPO
    VM --> GEMINI
    REPO <--> ROOM
    REPO --> FB
    REPO --> PAY
    LOC --> OSM
```

---

### 2.6. Sơ đồ tuần tự xác thực giao dịch (2FA OTP + eKYC)

```mermaid
sequenceDiagram
    actor User as Khách hàng
    participant UI as AccountsAndTransferScreen
    participant VM as BankViewModel
    participant Dialog as TwoFactorOtpDialog
    participant Repo as BankRepository
    participant DB as Room + Firestore

    User->>UI: Nhập thông tin chuyển khoản (>= 10.000.000đ)
    UI->>VM: requestTransfer(...)
    VM->>VM: Kiểm tra requiresEkycForAmount(amount) -> true
    VM-->>Dialog: Hiển thị mã OTP 6 số & Cảnh báo eKYC
    alt Khách hàng chưa xác thực eKYC
        User->>Dialog: Nhấn "Verify eKYC Face First"
        Dialog-->>User: Mở CameraX quét khuôn mặt & lưu ảnh
    end
    User->>Dialog: Nhập đúng mã OTP 6 chữ số & Xác nhận
    Dialog->>VM: confirmPendingTwoFactor(enteredOtp)
    VM->>Repo: transferMoney(..., otpVerified=true, ekycVerified=true)
    Repo->>Repo: Kiểm tra số dư >= amount & điều kiện bảo mật
    Repo->>DB: Trừ tiền Checking, ghi TransactionEntity, đồng bộ Firestore
    DB-->>VM: Phát Flow cập nhật số dư & lịch sử mới
    VM-->>UI: Hiển thị kết quả giao dịch thành công
```

---

## CHƯƠNG 3: HIỆN THỰC HỆ THỐNG (IMPLEMENTATION)

### 3.1. Công nghệ và Thư viện sử dụng (`gradle/libs.versions.toml`)

| Thành phần | Công nghệ / Thư viện | Phiên bản | Vai trò trong đồ án |
| :--- | :--- | :--- | :--- |
| **Ngôn ngữ & Build** | Kotlin / AGP / KSP | `2.0.21` / `8.7.2` | Phát triển ứng dụng Android hiện đại, tối ưu hiệu năng |
| **Giao diện (UI)** | Jetpack Compose BOM & Material 3 | `2024.11.00` | Xây dựng UI reactive, hỗ trợ thẻ tài khoản, biểu mẫu, dialog |
| **Điều hướng** | Navigation Compose | `2.8.4` | Điều hướng đa màn hình giữa Customer Portal và Officer Portal |
| **CSDL Cục bộ** | Room SQLite (`room-runtime`, `room-ktx`) | `2.6.1` | Lưu trữ Users, Accounts, Transactions, Branches, Bills |
| **CSDL Đám mây** | Firebase BOM (`firestore-ktx`, `auth-ktx`) | `33.6.0` | Đồng bộ hồ sơ, tài khoản và giao dịch lên Google Firebase |
| **Camera eKYC** | CameraX (`core`, `camera2`, `lifecycle`, `view`) | `1.4.0` | Mở camera trước chụp khuôn mặt xác thực sinh trắc học |
| **Bản đồ & GPS** | OSMDroid & Play Services Location | `6.1.20` / `21.3.0` | Bản đồ OpenStreetMap trực quan và lấy tọa độ GPS thực tế |
| **Mạng & AI** | OkHttp & Gemini REST API | `4.12.0` | Gửi prompt ngữ cảnh tài khoản tới Gemini AI và nhận deep-link |

---

### 3.2. Cấu trúc mã nguồn (`app/src/main/java/com/tdtu/smartbank/`)

```text
com.tdtu.smartbank/
├── MainActivity.kt                  # Entry point, thiết lập CompositionLocal song ngữ & NavHost
├── ai/
│   └── GeminiChatService.kt         # Tích hợp Gemini AI + offline fallback + ChatActionRoute deep-links
├── data/
│   ├── model/Enums.kt               # UserRole, AccountType, MortgageSchedule, TransactionType, PaymentGateway
│   ├── local/
│   │   ├── AppDatabase.kt           # Room Database v1 + Callback pre-seed dữ liệu mẫu TDTU Quận 7
│   │   ├── dao/BankDao.kt           # Các truy vấn Flow & suspend CRUD
│   │   └── entity/Entities.kt       # 5 bảng Entity + hàm tính lãi Saving & trả góp Mortgage
│   ├── remote/
│   │   └── FirebaseSyncService.kt   # Đồng bộ dữ liệu an toàn lên Cloud Firestore
│   └── repository/
│       └── BankRepository.kt        # Nghiệp vụ xác thực, tạo tài khoản, chuyển tiền, thanh toán hóa đơn
├── ui/
│   ├── navigation/Screen.kt         # Định nghĩa 7 tuyến màn hình (Login, Home, Accounts, Utilities, Map, AiChat, Officer)
│   ├── theme/Theme.kt               # Bảng màu thương hiệu TDT SmartBank (Navy - Crimson - Emerald - Slate)
│   ├── viewmodel/BankViewModel.kt   # StateFlow quản lý phiên đăng nhập, 2FA OTP, bản đồ, chatbot
│   └── screens/
│       ├── LoginAndEkycScreen.kt    # Đăng nhập, chuyển ngôn ngữ EN/VI, CameraX eKYC, 2FA OTP Dialog
│       ├── CustomerHomeScreen.kt    # Trang chủ khách hàng, tổng quan 3 loại tài khoản, sửa hồ sơ
│       ├── AccountsAndTransferScreen.kt # Chi tiết Checking/Saving/Mortgage, Nạp/Rút, Chuyển tiền, Lịch sử
│       ├── UtilitiesScreen.kt       # Hóa đơn Điện EVN / Nước SAWACO, Nạp ĐT, Đặt vé & TMĐT
│       ├── BranchMapScreen.kt       # Bản đồ OSMDroid + GPS + Tuyến đường đi bộ ngắn nhất Dijkstra
│       ├── AiChatbotScreen.kt       # Chat với Gemini AI kèm nút điều hướng Deep-link
│       └── OfficerDashboardScreen.kt# Cổng nhân viên: Tạo KH, sửa hồ sơ, hỗ trợ eKYC, sửa lãi suất
└── utils/
    ├── AppLocale.kt                 # Hệ thống chuyển đổi ngôn ngữ Tiếng Anh (EN) / Tiếng Việt (VI) thời gian thực
    ├── SecurityUtils.kt             # Băm mật khẩu SHA-256, sinh OTP 6 số, ngưỡng eKYC 10.000.000 VNĐ
    └── WalkingRouter.kt             # Thuật toán Haversine + Dijkstra tìm đường đi bộ ngắn nhất tới chi nhánh
```

---

### 3.3. Giải thích một số xử lý nghiệp vụ quan trọng

1. **Tính lãi Tiết kiệm và Kỳ trả góp Vay thế chấp (`Entities.kt`):**
   * *Lãi hàng tháng tài khoản Saving:*  
     $$\text{Monthly Profit} = \text{Balance} \times \frac{\text{Annual Rate (\%)}}{100 \times 12}$$
   * *Khoản trả góp tài khoản Mortgage:* Tính theo công thức niên kim cố định (Annuity) hàng tháng $M$, và khi người dùng chuyển chế độ sang **Mỗi 2 tuần (Bi-weekly - 26 kỳ/năm)** trong `AccountsAndTransferScreen`, hệ thống quy đổi chính xác thành $\frac{M \times 12}{26}$.
2. **Thuật toán tìm đường đi bộ ngắn nhất (`WalkingRouter.kt`):**
   * Sử dụng công thức **Haversine** tính khoảng cách trắc địa trên mặt cầu Trái Đất giữa tọa độ GPS hiện tại của người dùng, các nút giao lộ trọng điểm quanh Đại học Tôn Đức Thắng (Nguyễn Hữu Thọ, Nguyễn Văn Linh, Nguyễn Thị Tháp, Phú Mỹ Hưng) và các chi nhánh ngân hàng.
   * Áp dụng thuật toán **Dijkstra** với hệ số đường đi bộ (`1.12`) để tìm lộ trình ngắn nhất, trả về danh sách `waypoints` vẽ `Polyline` trực tiếp trên bản đồ **OSMDroid** kèm thời gian ước tính (tốc độ đi bộ ~78m/phút).
3. **Cơ chế song ngữ linh hoạt (`AppLocale.kt`):**
   * Sử dụng `CompositionLocalProvider(LocalAppStrings provides strings)` tại `MainActivity.kt` cho phép chuyển đổi tức thì toàn bộ giao diện, danh mục và ngôn ngữ phản hồi của Chatbot giữa **Tiếng Việt** và **English** mà không cần khởi động lại ứng dụng.

---

## CHƯƠNG 4: GIAO DIỆN NGƯỜI DÙNG VÀ CHỨC NĂNG (USER INTERFACE)

*(Lưu ý khi xuất file Word/PDF nộp bài: Chạy ứng dụng trên Android Emulator, chụp màn hình từng chức năng và dán vào các khung `[Chèn ảnh chụp màn hình ...]` bên dưới).*

### 4.1. Màn hình Đăng nhập, Đăng ký, Đổi ngôn ngữ & Xác thực eKYC (`LoginAndEkycScreen`)
* Hỗ trợ đăng nhập theo 2 vai trò: Khách hàng (`customer@tdtu.edu.vn / 123456`, `nam.tran@tdtu.edu.vn / 123456`) và Nhân viên (`khanh.officer@tdtu.edu.vn / officer123`, `officer@tdtu.edu.vn / officer123`), đồng thời có tab **Đăng ký** để tạo tài khoản khách hàng mới.
* Nút chuyển đổi **EN / VI** ngay góc trên màn hình.
* Hộp thoại `EkycFaceCaptureDialog` dùng **CameraX** bật camera trước chụp ảnh khuôn mặt lưu thành file nội bộ và cập nhật cờ `ekycVerified = true`.

> `[Chèn ảnh chụp màn hình: Đăng nhập & Hộp thoại quét khuôn mặt eKYC]`

### 4.2. Trang chủ Khách hàng, Hồ sơ & Đăng xuất (`CustomerHomeScreen`)
* Hiển thị lời chào cá nhân hóa, huy hiệu trạng thái xác thực eKYC, nút đổi ngôn ngữ **VI / EN**, nút **Đăng xuất** và tổng số dư quy đổi của 3 loại tài khoản (**Checking**, **Saving**, **Mortgage**).
* Cho phép khách hàng nhấn **Hồ sơ** để cập nhật Họ tên, Số điện thoại và Địa chỉ, hoặc bấm nút **eKYC** để quét khuôn mặt nếu chưa xác thực.

> `[Chèn ảnh chụp màn hình: Trang chủ Khách hàng & Sửa thông tin cá nhân]`

### 4.3. Quản lý Tài khoản, Chuyển tiền & 2FA OTP (`AccountsAndTransferScreen`)
* Chế độ xem thẻ tách biệt cho:
  * **Checking:** Số dư khả dụng, nút Nạp tiền / Rút tiền nhanh.
  * **Saving:** Số dư, Lãi suất %/năm và Tiền lãi ước tính hàng tháng.
  * **Mortgage:** Dư nợ còn lại, nút chuyển đổi hiển thị số tiền phải trả **Hàng tháng** vs **Mỗi 2 tuần**.
* Biểu mẫu chuyển tiền chọn **Nội bộ (TDT SmartBank)** hoặc **Liên ngân hàng (Vietcombank, BIDV, OCB)**, chọn cổng **TDT Core / VNPay QR / Stripe**, bắt buộc nhập **OTP 6 chữ số** (và yêu cầu eKYC nếu số tiền `>= 10.000.000 VNĐ`).
* Danh sách Lịch sử giao dịch có mã tham chiếu (`TXN...`), tên đối tác, cổng thanh toán và nhãn xác thực `OTP + eKYC`.

> `[Chèn ảnh chụp màn hình: Chi tiết 3 loại tài khoản, Chuyển khoản & Hộp thoại nhập OTP 2FA]`

### 4.4. Tiện ích cuộc sống (`UtilitiesScreen`)
* Thanh toán hóa đơn điện (**EVN HCMC**) và nước (**SAWACO**) đang chờ.
* Nạp tiền điện thoại nhanh theo nhà mạng (`Viettel`, `Mobifone`, `Vinaphone`) và mệnh giá.
* Mua **vé máy bay**, **vé xem phim**, **đặt phòng khách sạn** và thanh toán **thương mại điện tử**. Mọi giao dịch đều qua xác thực 2FA OTP.

> `[Chèn ảnh chụp màn hình: Thanh toán hóa đơn EVN/SAWACO, Nạp điện thoại & Đặt vé]`

### 4.5. Định vị & Dẫn đường đi bộ ngắn nhất (`BranchMapScreen`)
* Hiển thị bản đồ **OpenStreetMap (OSMDroid)** với marker vị trí người dùng và 4 chi nhánh TDT SmartBank tại Quận 7.
* Vẽ tuyến đường đi bộ ngắn nhất màu xanh đến chi nhánh gần nhất (ví dụ: *TDT SmartBank — Tan Phong Campus Branch*), hiển thị quãng đường (mét) và thời gian đi bộ dự kiến (phút).

> `[Chèn ảnh chụp màn hình: Bản đồ OSMDroid hiển thị lộ trình đi bộ ngắn nhất]`

### 4.6. Trợ lý AI Chatbot (`AiChatbotScreen`)
* Người dùng đặt câu hỏi tự nhiên bằng tiếng Việt hoặc tiếng Anh (ví dụ: *"Thanh toán hóa đơn tháng"*, *"Nạp điện thoại"*, *"Xem giao dịch trong tháng"*, *"Tìm chi nhánh gần nhất"*).
* Chatbot trả lời kèm các nút **Deep-link** bấm vào sẽ chuyển thẳng đến màn hình chức năng tương ứng.

> `[Chèn ảnh chụp màn hình: Màn hình Chatbot AI với các nút điều hướng nhanh]`

### 4.7. Cổng Nhân viên Ngân hàng (`OfficerDashboardScreen`)
* Dành riêng cho `UserRole.OFFICER`:
  * **Tạo khách hàng mới:** Khởi tạo đồng thời hồ sơ khách hàng, tài khoản Checking và tài khoản Saving ban đầu.
  * **Chỉnh sửa thông tin khách hàng** và **hỗ trợ quét eKYC** trực tiếp cho khách hàng tại quầy.
  * **Điều chỉnh lãi suất Saving (%/năm)** cho từng khách hàng theo chính sách mới của ngân hàng.

> `[Chèn ảnh chụp màn hình: Giao diện Quản trị của Nhân viên ngân hàng]`

---

## CHƯƠNG 5: KIỂM THỬ, ĐÓNG GÓI GOOGLE PLAY & KỊCH BẢN DEMO

### 5.1. Kiểm thử chức năng chính (Test Cases)

| Mã TC | Kịch bản kiểm thử | Kết quả mong đợi | Trạng thái |
| :-: | :--- | :--- | :-: |
| **TC01** | Đăng nhập sai mật khẩu / đúng tài khoản `customer@tdtu.edu.vn` | Báo lỗi khi sai; vào `CustomerHomeScreen` khi đúng | Đạt |
| **TC02** | Chuyển khoản `12.000.000 VNĐ` khi chưa xác thực eKYC | Hệ thống chặn giao dịch, yêu cầu quét khuôn mặt eKYC + nhập OTP 6 số | Đạt |
| **TC03** | Nhập sai mã OTP 2FA khi thanh toán hóa đơn EVN | Từ chối ghi database, số dư tài khoản giữ nguyên | Đạt |
| **TC04** | Nhân viên ngân hàng thay đổi lãi suất Saving lên `6.8%/năm` | Tài khoản Saving của khách cập nhật ngay lãi suất mới và tiền lãi tháng mới | Đạt |
| **TC05** | Hỏi Chatbot *"Tôi muốn nạp tiền điện thoại và xem chi nhánh gần nhất"* | Chatbot trả lời đúng ngữ cảnh và hiển thị 2 nút deep-link điều hướng đúng trang | Đạt |

### 5.2. Quy trình đóng gói & phát hành lên Google Play Store (Technical Requirement #3)
1. **Cấu hình phát hành (`app/build.gradle.kts`):** Đã bật tối ưu mã nguồn và thu gọn kích thước (`isMinifyEnabled = true`) kèm `proguard-rules.pro` cho bản `release`.
2. **Tạo khóa ký số (Signing Keystore):** Trong Android Studio chọn **Build -> Generate Signed Bundle / APK... -> Android App Bundle (`.aab`)**, tạo keystore `.jks` bảo mật.
3. **Kiểm thử bản Release:** Xuất file `.aab` hoặc `.apk` ký số để cài đặt thử trên thiết bị Android thật (API 26+).
4. **Đưa lên Google Play Console:** Tạo ứng dụng mới trên Google Play Console, tải lên file `app-release.aab`, khai báo quyền Camera/Location trong mục App Content, cập nhật ảnh chụp màn hình và gửi xét duyệt (Internal Testing / Production).

### 5.3. Kịch bản Video Demo (Technical Requirement #5 — Thời lượng gợi ý: 3–4 phút)
1. **0:00 – 0:30:** Giới thiệu tên app **TDT SmartBank**, đổi ngôn ngữ **VI / EN**, đăng nhập tài khoản **Khách hàng**.
2. **0:30 – 1:15:** Xem trang chủ, quét **eKYC CameraX**, xem **Checking / Saving / Mortgage** (bật tắt lịch trả góp *Monthly / Bi-weekly*), thử chuyển khoản có **2FA OTP**.
3. **1:15 – 2:00:** Demo thanh toán **hóa đơn Điện/Nước**, **Nạp tiền điện thoại** và **Đặt vé**.
4. **2:00 – 2:40:** Mở màn hình **Chi nhánh (Map)** hiển thị GPS + đường đi bộ ngắn nhất; mở **AI Chatbot** hỏi câu hỏi và bấm nút **Deep-link** nhảy thẳng sang màn hình chức năng.
5. **2:40 – 3:30:** Đăng xuất, đăng nhập bằng tài khoản **Nhân viên ngân hàng (`officer@tdtu.edu.vn`)**, tạo khách hàng mới và cập nhật lãi suất Saving.

---

## CHƯƠNG 6: KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

### 6.1. Kết luận
Ứng dụng **TDT SmartBank** đã hoàn thành **100% các yêu cầu nghiệp vụ và kỹ thuật** của đồ án môn *Mobile Apps Development* tại Đại học Tôn Đức Thắng: đầy đủ phân quyền Customer/Officer, bảo mật eKYC CameraX + 2FA OTP, 3 loại tài khoản tài chính, thanh toán đa tiện ích, định vị tìm đường đi bộ ngắn nhất bằng thuật toán Dijkstra, trợ lý ảo Gemini AI có deep-link và hỗ trợ song ngữ Việt – Anh.

### 6.2. Hướng phát triển tương lai
* Tích hợp xác thực vân tay/sinh trắc học phần cứng qua `androidx.biometric.BiometricPrompt`.
* Kết nối SDK thanh toán trực tuyến thực tế (VNPay Sandbox Merchant API & Stripe PaymentSheet) và nhận diện khuôn mặt đối chiếu thời gian thực bằng ML Kit Face Detection.
* Hỗ trợ quét mã **VietQR** chuyển khoản nhanh bằng CameraX ImageAnalysis.

---

## CHƯƠNG 7: TÀI LIỆU THAM KHẢO (REFERENCES)

1. **Google Android Developers**, *Jetpack Compose Documentation — Thinking in Compose & Material 3*, Google LLC, 2025. Truy cập tại: https://developer.android.com/develop/ui/compose
2. **Google Android Developers**, *Guide to App Architecture (MVVM, Unidirectional Data Flow & Repository Pattern)*, Google LLC, 2025. Truy cập tại: https://developer.android.com/topic/architecture
3. **JetBrains**, *Kotlin Language Documentation & Kotlin Coroutines / StateFlow Guide*, JetBrains s.r.o., 2025. Truy cập tại: https://kotlinlang.org/docs/home.html
4. **Google Android Developers**, *Save data in a local database using Room (SQLite ORM)*, Google LLC, 2025. Truy cập tại: https://developer.android.com/training/data-storage/room
5. **Google Android Developers**, *CameraX Overview — Preview & ImageCapture Use Cases*, Google LLC, 2025. Truy cập tại: https://developer.android.com/media/camera/camerax
6. **Google Firebase**, *Cloud Firestore & Firebase Authentication for Android*, Google LLC, 2025. Truy cập tại: https://firebase.google.com/docs/firestore
7. **Google AI for Developers**, *Gemini API Documentation — Text Generation & Structured Prompts*, Google LLC, 2025. Truy cập tại: https://ai.google.dev/gemini-api/docs
8. **osmdroid Contributors**, *osmdroid — OpenStreetMap Tools for Android (MapView, Marker & Polyline)*, GitHub Open Source, 2025. Truy cập tại: https://github.com/osmdroid/osmdroid
9. **Google Play Services**, *Fused Location Provider API (`com.google.android.gms.location`)*, Google LLC, 2025. Truy cập tại: https://developers.google.com/location-context/fused-location-provider
10. **Dijkstra, E. W.**, *"A note on two problems in connexion with graphs"*, Numerische Mathematik, Vol. 1, pp. 269–271, 1959 *(Cơ sở thuật toán tìm đường đi bộ ngắn nhất trong `WalkingRouter.kt`)*.
11. **Square, Inc.**, *OkHttp — An HTTP & HTTP/2 Client for Android and Java Applications*, GitHub Open Source, 2025. Truy cập tại: https://square.github.io/okhttp/
12. **VNPAY & Stripe Inc.**, *Payment Gateway Integration & Mobile Checkout Specifications*, 2025. Truy cập tại: https://sandbox.vnpayment.vn/apis/ và https://docs.stripe.com/payments/mobile
13. **Google Android Developers**, *Publish your app on Google Play (App Signing & Android App Bundle `.aab`)*, Google LLC, 2025. Truy cập tại: https://developer.android.com/studio/publish

