# app/proguard-rules.pro
# Quy tắc R8 cho bản release - Bùi Quang Duy (231A290127)

# 1. Giữ nguyên tên trường của các lớp mô hình dữ liệu (phục vụ Gson / phản chiếu / Intent)
-keep class vn.edu.vhu.ltdd.a14_231a290127.SinhVien { <fields>; <methods>; }
-keep class vn.edu.vhu.ltdd.a14_231a290127.model.** { <fields>; }

# 2. Giữ các thành viên đặc biệt của lớp cài đặt Serializable (truyền SinhVien qua Intent)
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# 3. Giữ hàm dựng View được hệ thống gọi khi inflate từ XML
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}

# 4. Giữ các hàm sự kiện android:onClick khai báo từ XML trong Activity
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

# 5. Xuất bản đồ giải mã tên lớp/hàm bị rút gọn ra tệp mapping.txt
-printmapping mapping.txt
