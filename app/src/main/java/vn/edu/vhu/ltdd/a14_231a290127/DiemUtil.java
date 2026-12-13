package vn.edu.vhu.ltdd.a14_231a290127;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp LOGIC THUẦN xử lý tính toán điểm và thống kê sinh viên.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Lớp này không import bất kỳ thư viện nào của Android (Context, View, Activity...)
 * nên có thể kiểm thử trực tiếp bằng JUnit trên JVM trong thư mục src/test/java.
 */
public final class DiemUtil {

    private DiemUtil() {
        // Lớp tiện ích, không cho phép khởi tạo đối tượng
    }

    /**
     * Tính điểm trung bình có trọng số, làm tròn 2 chữ số thập phân.
     *
     * @param diem    mảng điểm thành phần (mỗi điểm nằm trong khoảng 0..10)
     * @param trongSo mảng trọng số tương ứng, cùng độ dài với mảng điểm
     * @return điểm trung bình làm tròn 2 chữ số thập phân
     * @throws IllegalArgumentException nếu mảng null, rỗng, lệch độ dài,
     *                                  trọng số âm hoặc tổng trọng số bằng 0
     */
    public static double trungBinhCoTrongSo(double[] diem, double[] trongSo) {
        if (diem == null || trongSo == null) {
            throw new IllegalArgumentException("Mảng điểm hoặc trọng số null");
        }
        if (diem.length == 0 || diem.length != trongSo.length) {
            throw new IllegalArgumentException("Hai mảng phải khác rỗng và cùng độ dài");
        }
        double tuSo = 0;
        double mauSo = 0;
        for (int i = 0; i < diem.length; i++) {
            if (trongSo[i] < 0) {
                throw new IllegalArgumentException("Trọng số không được âm: " + trongSo[i]);
            }
            tuSo += diem[i] * trongSo[i];
            mauSo += trongSo[i];
        }
        if (mauSo == 0) {
            throw new IllegalArgumentException("Tổng trọng số bằng 0");
        }
        return Math.round(tuSo / mauSo * 100) / 100.0;
    }

    /**
     * Tính điểm trung bình cộng của danh sách điểm (bỏ qua phần tử null).
     * Danh sách null, rỗng hoặc toàn phần tử null trả về 0.0.
     */
    public static double trungBinhDanhSach(List<Double> dsDiem) {
        if (dsDiem == null || dsDiem.isEmpty()) {
            return 0.0;
        }
        List<Double> hopLe = new ArrayList<>();
        for (Double d : dsDiem) {
            if (d != null) {
                hopLe.add(d);
            }
        }
        if (hopLe.isEmpty()) {
            return 0.0;
        }
        double[] diem = new double[hopLe.size()];
        double[] trongSo = new double[hopLe.size()];
        for (int i = 0; i < hopLe.size(); i++) {
            diem[i] = hopLe.get(i);
            trongSo[i] = 1.0;
        }
        return trungBinhCoTrongSo(diem, trongSo);
    }

    /**
     * Xếp loại học lực theo thang điểm 10:
     * Xuất sắc >= 9, Giỏi >= 8, Khá >= 7, Trung bình >= 5, còn lại Yếu.
     */
    public static String xepLoai(double diem) {
        if (Double.isNaN(diem) || diem < 0 || diem > 10) {
            throw new IllegalArgumentException("Điểm ngoài khoảng 0–10: " + diem);
        }
        if (diem >= 9) return "Xuất sắc";
        if (diem >= 8) return "Giỏi";
        if (diem >= 7) return "Khá";
        if (diem >= 5) return "Trung bình";
        return "Yếu";
    }

    /**
     * Đếm số sinh viên đạt (điểm >= 5.0) trong danh sách.
     * Bỏ qua phần tử null thay vì ném ngoại lệ.
     */
    public static int demDat(List<Double> dsDiem) {
        if (dsDiem == null) return 0;
        int dem = 0;
        for (Double d : dsDiem) {
            if (d != null && d >= 5) {
                dem++;
            }
        }
        return dem;
    }

    /**
     * Tỉ lệ sinh viên đạt tính theo phần trăm, làm tròn 1 chữ số thập phân.
     * Danh sách null hoặc rỗng trả về 0.0 (không chia cho 0).
     */
    public static double tiLeDat(List<Double> dsDiem) {
        if (dsDiem == null || dsDiem.isEmpty()) return 0;
        double tiLe = demDat(dsDiem) * 100.0 / dsDiem.size();
        return Math.round(tiLe * 10) / 10.0;
    }
}
