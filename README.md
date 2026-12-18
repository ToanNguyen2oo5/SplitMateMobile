# SplitMate – Ứng dụng quản lý & chia sẻ chi tiêu nhóm

Bài tập lớn học phần **Phát triển ứng dụng trên thiết bị di động** – Nhóm 10, lớp 20261IT6029004,
Trường CNTT&TT – Đại học Công nghiệp Hà Nội. GVHD: Ths. Lê Nguyên Khôi.

| Thành viên | MSSV |
|---|---|
| Nguyễn Văn Toàn | 2023601618 |
| Trần Văn Quảng | 2023604384 |
| Quách Như Thành | 2023601889 |
| Nguyễn Văn Lương | 2023601769 |

## Chức năng

- **Quản lý nhóm**: tạo nhóm, khai báo thành viên bằng tên (không cần tài khoản), sửa/xóa nhóm.
- **Ghi nhận khoản chi**: nội dung, số tiền, ngày chi, danh mục, người trả, ảnh hóa đơn (Photo Picker).
- **Chia tiền linh hoạt**: chia đều / theo % / theo số tiền cụ thể, xem phần chia cập nhật tức thì.
  Phần lẻ do làm tròn được phân bổ để tổng phần chia luôn khớp với khoản chi.
- **Tra cứu**: xem, sửa, xóa khoản chi; lọc theo tháng hoặc danh mục.
- **Số dư & tất toán**: tính số dư ròng từng người, **tối giản công nợ** (tối đa n − 1 giao dịch),
  đánh dấu "Đã trả", hoàn tác, chia sẻ kết quả qua Android Sharesheet.
- **Thống kê**: biểu đồ tròn theo danh mục, tổng chi theo tháng.
- **Nhắc nợ**: gửi thông báo cục bộ liệt kê các khoản cần thanh toán.
- **Offline**: toàn bộ dữ liệu lưu bằng SQLite trên thiết bị. Ứng dụng không xử lý thanh toán thật.

## Công nghệ

Kotlin · Jetpack Compose · Material Design 3 · Navigation Compose · SQLite (`SQLiteOpenHelper`) ·
MVVM + Repository Pattern · JUnit 4.

## Cấu trúc package

```
com.nhom10.splitmate
├── data
│   ├── local
│   │   ├── database      # SplitMateDatabase (SQLiteOpenHelper, lược đồ 6 bảng)
│   │   ├── dao           # GroupDao, MemberDao, ExpenseDao, SettlementDao
│   │   └── entity        # Lớp ánh xạ bảng SQLite
│   ├── repository        # SplitMateRepositoryImpl
│   └── storage           # ImageStorageHelper (lưu ảnh hóa đơn)
├── domain
│   ├── model             # Group, Member, Expense, ExpenseSplit, Settlement, DebtSuggestion...
│   ├── repository        # SplitMateRepository (interface)
│   └── logic             # SplitCalculator, BalanceCalculator, DebtSimplifier
├── ui
│   ├── theme             # Color, Type, Theme (Material 3)
│   ├── navigation        # Screen, SplitMateNavGraph
│   ├── components        # MoneyTextField, MemberAvatar, CategoryPieChart, ExpenseItem...
│   └── screens           # splash, home, creategroup, groupdetail, addexpense,
│                         # expensedetail, settlement, members, statistics, settings
└── util                  # CurrencyFormatter, DateUtils, ShareUtils, DebtReminderNotifier
```

## Cơ sở dữ liệu

Các bảng `users`, `expense_groups`, `group_members`, `expenses`, `expense_splits`, `settlements`
theo thiết kế trong báo cáo (khóa ngoại `ON DELETE CASCADE`, ràng buộc `CHECK`, index theo nhóm).
Bảng nhóm đặt tên `expense_groups` (theo mục quy tắc đặt tên) để tránh trùng từ khóa `GROUPS` của SQLite.

## Build & chạy

Yêu cầu: Android Studio bản mới (AGP 9.4), JDK 17+, Android SDK Platform 37.1.

```bash
./gradlew assembleDebug        # build APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # chạy unit test cho thuật toán chia tiền & tối giản công nợ
```

> Trên Windows, nếu đường dẫn thư mục dự án có ký tự tiếng Việt, unit test có thể không chạy được
> (lỗi `ClassNotFoundException`). Hãy đặt dự án ở đường dẫn không dấu, ví dụ `D:\Projects\SplitMate`.
