package vn.edu.vhu.ltdd.a14_231a290127;

import java.io.Serializable;
import java.util.Locale;

/**
 * Mô hình một dòng dữ liệu trong bảng sinh_vien.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Khai báo serialVersionUID tường minh để khi R8 rút gọn/đổi tên ở bản release,
 * việc truyền đối tượng SinhVien qua Intent (Serializable) không bị lỗi lệch phiên bản lớp.
 */
public class SinhVien implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;              // -1 nghĩa là chưa lưu vào CSDL
    private String maSv;
    private String hoTen;
    private String lop;
    private double diem;
    private String email;         // có thể null

    public SinhVien(long id, String maSv, String hoTen, String lop, double diem, String email) {
        this.id = id;
        this.maSv = maSv;
        this.hoTen = hoTen;
        this.lop = lop;
        this.diem = diem;
        this.email = email;
    }

    public SinhVien(String maSv, String hoTen, String lop, double diem, String email) {
        this(-1, maSv, hoTen, lop, diem, email);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getMaSv() { return maSv; }
    public void setMaSv(String maSv) { this.maSv = maSv; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getLop() { return lop; }
    public void setLop(String lop) { this.lop = lop; }

    public double getDiem() { return diem; }
    public void setDiem(double diem) { this.diem = diem; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean laMoi() { return id <= 0; }

    public String diemHienThi() {
        return String.format(Locale.US, "%.1f", diem);
    }

    public String xepLoaiHienThi() {
        if (diem < 0 || diem > 10) {
            return "?";
        }
        return DiemUtil.xepLoai(diem);
    }
}
