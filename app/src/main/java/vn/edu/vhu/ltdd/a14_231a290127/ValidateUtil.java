package vn.edu.vhu.ltdd.a14_231a290127;

/**
 * Lớp LOGIC THUẦN kiểm tra và chuẩn hóa dữ liệu nhập của biểu mẫu sinh viên.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Quy ước: trả về chuỗi thông báo lỗi nếu dữ liệu sai, hoặc trả về null nếu hợp lệ.
 * Không phụ thuộc Android SDK nên chạy được trực tiếp bằng JUnit trên máy tính.
 */
public final class ValidateUtil {

    private ValidateUtil() {
        // Lớp tiện ích, không cho phép khởi tạo đối tượng
    }

    /** Kiểm tra mã sinh viên: đúng 10 chữ số. */
    public static String kiemTraMaSv(String ma) {
        if (ma == null || ma.trim().isEmpty()) {
            return "Chưa nhập mã sinh viên";
        }
        String s = ma.trim();
        if (s.length() != 10) {
            return "Mã sinh viên phải có đúng 10 chữ số";
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return "Mã sinh viên chỉ gồm chữ số";
            }
        }
        return null;
    }

    /** Kiểm tra họ tên: ít nhất 2 từ, không được chứa chữ số. */
    public static String kiemTraHoTen(String ten) {
        if (ten == null || ten.trim().isEmpty()) {
            return "Chưa nhập họ tên";
        }
        String s = chuanHoaKhoangTrang(ten);
        if (!s.contains(" ")) {
            return "Họ tên phải có ít nhất hai từ";
        }
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                return "Họ tên không được chứa chữ số";
            }
        }
        return null;
    }

    /**
     * Kiểm tra email (không bắt buộc nhập: rỗng hoặc null là hợp lệ).
     * Khi có nhập: phải có đúng 1 ký tự @, phần trước @ khác rỗng,
     * phần tên miền sau @ có dấu chấm và không bắt đầu/kết thúc bằng dấu chấm.
     */
    public static String kiemTraEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String s = email.trim();
        if (s.contains(" ")) {
            return "Email không được chứa khoảng trắng";
        }
        int at = s.indexOf('@');
        if (at <= 0) {
            return "Email phải có ký tự @";
        }
        if (s.indexOf('@', at + 1) >= 0) {
            return "Email chỉ được có một ký tự @";
        }
        String mien = s.substring(at + 1);
        if (!mien.contains(".") || mien.startsWith(".") || mien.endsWith(".")) {
            return "Phần sau @ chưa hợp lệ";
        }
        return null;
    }

    /** Kiểm tra điểm: số thực trong khoảng 0–10, chấp nhận cả dấu phẩy thập phân. */
    public static String kiemTraDiem(String diem) {
        if (diem == null || diem.trim().isEmpty()) {
            return "Chưa nhập điểm";
        }
        double d;
        try {
            d = Double.parseDouble(diem.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return "Điểm phải là số";
        }
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            return "Điểm phải là số";
        }
        if (d < 0 || d > 10) {
            return "Điểm phải trong khoảng 0–10";
        }
        return null;
    }

    /**
     * Chuyển chuỗi điểm hợp lệ (chấp nhận cả dấu phẩy và dấu chấm) sang số thực double.
     *
     * @throws IllegalArgumentException nếu chuỗi điểm không hợp lệ
     */
    public static double docDiem(String diem) {
        String loi = kiemTraDiem(diem);
        if (loi != null) {
            throw new IllegalArgumentException(loi);
        }
        return Double.parseDouble(diem.trim().replace(',', '.'));
    }

    /** Cắt khoảng trắng hai đầu và gộp nhiều khoảng trắng liên tiếp thành 1 khoảng trắng. */
    public static String chuanHoaKhoangTrang(String chuoi) {
        if (chuoi == null) {
            return "";
        }
        return chuoi.trim().replaceAll("\\s+", " ");
    }
}
