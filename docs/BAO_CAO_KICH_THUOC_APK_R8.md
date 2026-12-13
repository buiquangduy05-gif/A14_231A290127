# Bài Nâng Cao 2: Đo và Phân Tích Kích Thước APK Release Trước & Sau R8

- **Sinh viên thực hiện:** Bùi Quang Duy
- **MSSV:** `231A290127`
- **Học phần:** INT4211 – Lập trình trên các thiết bị di động (Lab A14)

---

## 1. Phương pháp đo

Trong tệp `app/build.gradle.kts`, biến cờ `batR8 = !project.hasProperty("tatR8")` được cấu hình cho `buildTypes.release` để có thể xuất hai bản APK Release đã ký bằng cùng một kho khóa (`signingConfigs.release`) trên cùng một mã nguồn:

1. **Bản TRƯỚC khi bật R8** (`isMinifyEnabled = false`, `isShrinkResources = false`):
   ```bash
   ./gradlew assembleRelease -PtatR8=true
   ```
2. **Bản SAU khi bật R8** (`isMinifyEnabled = true`, `isShrinkResources = true` + `proguard-rules.pro`):
   ```bash
   ./gradlew assembleRelease
   ```

---

## 2. Bảng kết quả đo thực tế

| Hạng mục đo | Trước R8 (`tatR8=true`) | Sau R8 (Mặc định) | Dung lượng giảm | Tỉ lệ giảm |
| :--- | ---: | ---: | ---: | ---: |
| **Tổng kích thước tệp APK** | **5,603,814 B** (5,472.47 KB / **5.34 MB**) | **2,328,753 B** (2,274.17 KB / **2.22 MB**) | **3,275,061 B** (3,198.30 KB / **3.12 MB**) | **-58.44%** |
| Mã thực thi DEX (`classes*.dex` nén) | 3,761,943 B (2 tệp DEX) | 998,522 B (1 tệp DEX) | 2,763,421 B | **-73.46%** |
| Tài nguyên (`res/` + `resources.arsc` nén) | 1,685,850 B (931 mục) | 1,203,309 B (715 mục) | 482,541 B (loại bỏ 216 mục) | **-28.62%** |
| Chữ ký & siêu dữ liệu (`META-INF`, Manifest...) | 26,718 B | 25,276 B | 1,442 B | **-5.40%** |

---

## 3. Nhận xét kỹ thuật

1. **Hiệu quả trên mã bytecode (`-73.46%`):** Bản chưa bật R8 phải gánh toàn bộ mã nguồn của các thư viện `AppCompat`, `Material Components`, `RecyclerView`, `CoordinatorLayout` khiến APK bị tách thành **2 tệp MultiDex** (`classes.dex` và `classes2.dex`). Sau khi R8 quét cây lời gọi (tree-shaking) và rút gọn tên lớp/phương thức, toàn bộ bytecode gộp gọn lại chỉ còn **1 tệp `classes.dex` duy nhất** dưới 1 MB.
2. **Hiệu quả thu gọn tài nguyên (`-28.62%`):** Cờ `isShrinkResources = true` phối hợp cùng R8 đã loại bỏ **216 tệp/mục tài nguyên** không được tham chiếu tới trong các thư viện giao diện Material3/AppCompat.
3. **Đảm bảo tính đúng đắn ở bản Release:** Nhờ cấu hình `-keep` cho lớp mô hình `SinhVien` và giao diện `java.io.Serializable` (kèm `serialVersionUID = 1L`) trong `app/proguard-rules.pro`, chức năng truyền đối tượng `SinhVien` qua `Intent` để cập nhật dữ liệu hoạt động ổn định giống hệt bản Debug.
