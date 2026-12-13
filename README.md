# Lab A14 – Gỡ lỗi, Kiểm thử & Đóng gói ứng dụng Android

- **Môn học:** INT4211 – Lập trình trên các thiết bị di động
- **Sinh viên thực hiện:** Bùi Quang Duy
- **MSSV:** `231A290127`

## Cấu trúc chính

- `app/src/main/java/vn/edu/vhu/ltdd/a14_231a290127/`
  - `DiemUtil.java`: Lớp logic Java thuần xử lý điểm trung bình có trọng số, điểm trung bình danh sách, xếp loại học lực, đếm số đạt và tỉ lệ đạt.
  - `ValidateUtil.java`: Lớp logic Java thuần kiểm tra dữ liệu biểu mẫu sinh viên (mã SV, họ tên, điểm, email) và chuẩn hóa chuỗi.
  - `MainActivity.java`, `FormActivity.java`, `SinhVienDao.java`, `DbHelper.java`, `SinhVienAdapter.java`, `SinhVien.java`: Ứng dụng Quản lý Sinh viên (tiếp nối từ Lab A13) sử dụng `TAG = "A14_231A290127"`.
- `app/src/test/java/vn/edu/vhu/ltdd/a14_231a290127/`
  - `DiemUtilTest.java` (16 hàm `@Test`) & `ValidateUtilTest.java` (18 hàm `@Test`): Tổng cộng **34 bài kiểm thử JUnit** bao gồm ca thường, ca giá trị biên, ca rỗng/null và ca ném ngoại lệ.
- `app/build.gradle.kts` & `app/proguard-rules.pro`: Cấu hình `signingConfigs` đọc từ `keystore.properties` (nằm trong `.gitignore`, không đưa kho khóa `.jks` lên Git) và rút gọn mã với R8 (`isMinifyEnabled = true`, `isShrinkResources = true`).

## Lệnh chạy kiểm thử & đóng gói

```bash
# Chạy toàn bộ 34 bài kiểm thử đơn vị JUnit trên JVM
./gradlew testDebugUnitTest

# Đóng gói bản APK Release (khi có cấu hình keystore.properties cục bộ)
./gradlew assembleRelease
```
