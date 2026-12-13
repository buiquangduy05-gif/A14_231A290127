# Lab A14 – Gỡ lỗi, Kiểm thử & Đóng gói ứng dụng Android

- **Học phần:** INT4211 – Lập trình trên các thiết bị di động
- **Sinh viên thực hiện:** Bùi Quang Duy
- **MSSV:** `231A290127`
- **Bản phát hành APK Release đã ký:** [GitHub Releases v1.1](https://github.com/buiquangduy05-gif/A14_231A290127/releases/tag/v1.1)

---

## I. Tổng quan Phần Cơ Bản đã thực hiện

1. **Tách 2 lớp logic Java thuần khỏi `Activity` của ứng dụng A13 (`0` import `android.*`):**
   - [`DiemUtil.java`](app/src/main/java/vn/edu/vhu/ltdd/a14_231a290127/DiemUtil.java): Tính điểm trung bình có trọng số, điểm trung bình danh sách, xếp loại học lực, đếm số đạt và tỉ lệ phần trăm đạt.
   - [`ValidateUtil.java`](app/src/main/java/vn/edu/vhu/ltdd/a14_231a290127/ValidateUtil.java): Kiểm tra mã sinh viên (10 chữ số), họ tên (≥ 2 từ, không chứa số), điểm (0–10, hỗ trợ cả dấu phẩy `,` và dấu chấm `.`), email và chuẩn hóa chuỗi.
2. **Kiểm thử đơn vị JUnit 4 trên JVM (`34/34` hàm `@Test` PASS xanh 100%):**
   - [`DiemUtilTest.java`](app/src/test/java/vn/edu/vhu/ltdd/a14_231a290127/DiemUtilTest.java) (16 test) & [`ValidateUtilTest.java`](app/src/test/java/vn/edu/vhu/ltdd/a14_231a290127/ValidateUtilTest.java) (18 test): Bao phủ đầy đủ ca thường, ca giá trị biên, ca rỗng/`null` và ca ném ngoại lệ (`assertThrows`).
3. **Quy cách Logcat & Bảo mật đóng gói Release:**
   - Toàn bộ lớp Android dùng `TAG = "A14_231A290127"`, không sử dụng `System.out.println`.
   - Cấu hình `signingConfigs.release` đọc từ `keystore.properties` (đã chặn trong `.gitignore`, tệp `.jks` lưu ngoài repository), bật R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) kèm [`proguard-rules.pro`](app/proguard-rules.pro).

---

## II. Hai Bài Nâng Cao Đã Thực Hiện

### 1. Bài nâng cao 1: Kiểm thử giao diện tự động (UI Test) với Espresso

- **Tệp mã nguồn:** [`app/src/androidTest/java/vn/edu/vhu/ltdd/a14_231a290127/MainActivityEspressoTest.java`](app/src/androidTest/java/vn/edu/vhu/ltdd/a14_231a290127/MainActivityEspressoTest.java)
- **Cơ chế hoạt động:** Sử dụng `AndroidJUnit4`, `ActivityScenario<MainActivity>` và `Espresso`. Trước mỗi hàm `@Test` (`@Before`), cơ sở dữ liệu `quanlysv.db` được làm mới để đảm bảo mọi ca kiểm thử giao diện luôn độc lập và tái lập chính xác từ 4 bản ghi mẫu ban đầu.
- **4 kịch bản UI tự động đã cài đặt:**
  1. `manHinhChinh_hienThiThongTinCaNhanVaThongKeKhoiTao`: Kiểm tra màn hình chính hiển thị đúng thông tin sinh viên `Bùi Quang Duy – 231A290127` và thanh thống kê khởi tạo (`Tổng: 4`, `TB: 6.83`, `75.0% (3/4)`).
  2. `themSinhVienHopLe_danhSachTang1DongVaCapNhatTiLeDat`: Tự động bấm nút `+` (`fabThem`), điền đầy đủ thông tin sinh viên hợp lệ vào `FormActivity`, bấm `Lưu` và xác nhận danh sách tăng lên `Tổng: 5`, tỉ lệ đạt cập nhật thành `80.0% (4/5)`.
  3. `nhapDiemSaiKieuChu_hienBaoLoiDoVaKhongCrash`: Mô phỏng gõ chữ `"tám"` vào ô điểm, bấm `Lưu` và kiểm tra `edtDiem` hiển thị cảnh báo đỏ `hasErrorText("Điểm phải là số")` mà không gây crash ứng dụng.
  4. `nhapMaSinhVienTrung_hienBaoLoiMaTrung`: Mô phỏng nhập mã sinh viên đã tồn tại (`2310290127`), bấm `Lưu` và xác nhận `edtMaSv` báo lỗi `"Mã sinh viên này đã tồn tại"`.
- **Lệnh biên dịch & thực thi:**
  ```bash
  # Biên dịch gói APK kiểm thử Espresso
  ./gradlew assembleDebugAndroidTest

  # Chạy kiểm thử tự động trên máy ảo / điện thoại đang kết nối
  ./gradlew connectedDebugAndroidTest
  ```

---

### 2. Bài nâng cao 2: Đo và phân tích kích thước APK Release trước & sau R8

- **Tệp cấu hình & báo cáo chi tiết:** [`app/build.gradle.kts`](app/build.gradle.kts) & [`docs/BAO_CAO_KICH_THUOC_APK_R8.md`](docs/BAO_CAO_KICH_THUOC_APK_R8.md)
- **Cách thức đo:** Cấu hình biến `val batR8 = !project.hasProperty("tatR8")` trong `app/build.gradle.kts` để xuất hai bản APK Release đã ký trên cùng một mã nguồn:
  - Bản **Trước R8** (`isMinifyEnabled = false`, `isShrinkResources = false`): `./gradlew assembleRelease -PtatR8=true`
  - Bản **Sau R8** (`isMinifyEnabled = true`, `isShrinkResources = true`): `./gradlew assembleRelease`
- **Kết quả đo thực tế:**

| Thành phần trong APK | Trước khi bật R8 | Sau khi bật R8 | Dung lượng giảm | Tỉ lệ giảm |
| :--- | ---: | ---: | ---: | ---: |
| **Tổng kích thước tệp `app-release.apk`** | **5,603,814 B (5.34 MB)** | **2,328,753 B (2.22 MB)** | **3,275,061 B (3.12 MB)** | **-58.44%** |
| Mã thực thi DEX (`classes*.dex` nén) | 3,761,943 B *(2 tệp DEX)* | 998,522 B *(1 tệp DEX)* | 2,763,421 B | **-73.46%** |
| Tài nguyên (`res/` + `resources.arsc` nén) | 1,685,850 B *(931 mục)* | 1,203,309 B *(715 mục)* | 482,541 B *(xóa 216 mục)* | **-28.62%** |
| Chữ ký số & siêu dữ liệu (`META-INF`, Manifest) | 26,718 B | 25,276 B | 1,442 B | **-5.40%** |

- **Kết luận:** Việc bật R8 kết hợp `isShrinkResources = true` giúp giảm tới **58.44%** tổng dung lượng APK cài đặt (từ **5.34 MB** xuống còn **2.22 MB**), gom gọn 2 tệp MultiDex xuống còn 1 tệp `classes.dex` duy nhất và loại bỏ 216 tài nguyên thừa của thư viện Material/AppCompat, trong khi vẫn giữ ứng dụng chạy ổn định nhờ quy tắc bảo vệ `SinhVien` (`Serializable`) trong `proguard-rules.pro`.
