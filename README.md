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

Java 17 · XML Layout + ViewBinding · Material Components (Material Design 3) · SQLite (`SQLiteOpenHelper`) ·
MVVM (ViewModel + LiveData) + Repository Pattern · JUnit 4.

## Cấu trúc package (chia theo domain)

Mỗi domain (nghiệp vụ) có đủ `model` / `data` / `logic` / `ui` của riêng nó, nên 4 thành viên
có thể làm song song mà ít đụng file của nhau. Phần dùng chung nằm trong `core`.

```
com.nhom10.splitmate
├── SplitMateApp.java        # Application: khởi tạo CSDL và các Repository
├── core/                    # Dùng chung cho mọi domain
│   ├── database/            # SplitMateDatabase (SQLiteOpenHelper, lược đồ 6 bảng), CursorUtils
│   ├── session/             # CurrentUserManager (người dùng hiện tại)
│   ├── ui/                  # BaseActivity, UiUtils, TextInputDialog
│   ├── util/                # CurrencyFormatter, DateUtils, ShareUtils, MoneyTextWatcher, SimpleTextWatcher
│   └── AppExecutors.java    # Luồng nền cho thao tác SQLite
├── group/                   # Domain NHÓM
│   ├── model/               # Group, GroupSummary
│   ├── data/                # GroupDao, GroupRepository
│   └── ui/                  # GroupListActivity, CreateGroupActivity, GroupDetailActivity (+ ViewModel)
├── member/                  # Domain THÀNH VIÊN
│   ├── model/               # Member
│   ├── data/                # MemberDao, MemberRepository
│   └── ui/                  # MembersActivity, MembersViewModel, MemberAdapter
├── expense/                 # Domain KHOẢN CHI
│   ├── model/               # Expense, ExpenseSplit, SplitType, Category
│   ├── logic/               # SplitCalculator, SplitResult (chia đều / % / số tiền)
│   ├── data/                # ExpenseDao, ExpenseRepository, ReceiptStorage
│   └── ui/                  # ExpenseListFragment, AddExpenseActivity, ExpenseDetailActivity (+ ViewModel)
├── settlement/              # Domain CÔNG NỢ & TẤT TOÁN
│   ├── model/               # Settlement, SettlementStatus, DebtSuggestion, MemberBalance
│   ├── logic/               # BalanceCalculator, DebtSimplifier (tối giản công nợ)
│   ├── data/                # SettlementDao, SettlementRepository
│   ├── notify/              # DebtReminderNotifier (thông báo nhắc nợ)
│   └── ui/                  # BalanceFragment, SettlementActivity, SettlementViewModel
├── statistics/              # Domain THỐNG KÊ
│   ├── logic/               # StatisticsCalculator
│   └── ui/                  # StatisticsFragment, CategoryPieChartView (vẽ bằng Canvas)
├── settings/                # SettingsActivity
└── splash/                  # SplashActivity
```

Layout XML nằm trong `app/src/main/res/layout` (`activity_*`, `fragment_*`, `item_*`, `dialog_*`),
chuỗi tiếng Việt trong `res/values/strings.xml`.

Các lớp trong `*/logic` là Java thuần, không phụ thuộc Android nên được kiểm thử bằng JUnit
(`app/src/test`).

## Cơ sở dữ liệu

Các bảng `users`, `expense_groups`, `group_members`, `expenses`, `expense_splits`, `settlements`
theo thiết kế trong báo cáo (khóa ngoại `ON DELETE CASCADE`, ràng buộc `CHECK`, index theo nhóm).
Bảng nhóm đặt tên `expense_groups` (theo mục quy tắc đặt tên) để tránh trùng từ khóa `GROUPS` của SQLite.

## Build & chạy

Yêu cầu: Android Studio bản mới (AGP 9.4), JDK 17+, Android SDK Platform 37.1. Mở thư mục dự án bằng Android Studio rồi chạy cấu hình `app`.

```bash
./gradlew assembleDebug        # build APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # chạy unit test cho thuật toán chia tiền, tối giản công nợ và thống kê
```

> Trên Windows, nếu đường dẫn thư mục dự án có ký tự tiếng Việt, unit test có thể không chạy được
> (lỗi `ClassNotFoundException`). Hãy đặt dự án ở đường dẫn không dấu, ví dụ `D:\Projects\SplitMate`.
