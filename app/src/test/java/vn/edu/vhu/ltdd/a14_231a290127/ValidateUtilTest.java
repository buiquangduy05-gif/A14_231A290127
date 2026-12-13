package vn.edu.vhu.ltdd.a14_231a290127;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.Before;
import org.junit.Test;

/**
 * Kiểm thử đơn vị (Unit Test trên JVM) cho lớp ValidateUtil.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 */
public class ValidateUtilTest {

    private String maHopLe;
    private String tenHopLe;

    @Before
    public void chuanBi() {
        maHopLe = "2310290127";
        tenHopLe = "Bùi Quang Duy";
    }

    // ===================== kiemTraMaSv =====================

    @Test
    public void maSv_dungMuoiChuSo_hopLe() {
        assertNull(ValidateUtil.kiemTraMaSv(maHopLe));
    }

    @Test
    public void maSv_coKhoangTrangHaiDau_vanHopLe() {
        assertNull(ValidateUtil.kiemTraMaSv("   " + maHopLe + "   "));
    }

    @Test
    public void maSv_bienChinHoacMuoiMotChuSo_baoLoiDoDai() {
        assertEquals("Mã sinh viên phải có đúng 10 chữ số",
                ValidateUtil.kiemTraMaSv("231029012"));
        assertEquals("Mã sinh viên phải có đúng 10 chữ số",
                ValidateUtil.kiemTraMaSv("23102901279"));
    }

    @Test
    public void maSv_chuaChuCai_baoLoiKyTu() {
        assertEquals("Mã sinh viên chỉ gồm chữ số",
                ValidateUtil.kiemTraMaSv("231A290127"));
    }

    @Test
    public void maSv_nullHoacKhoangTrang_baoLoiTrong() {
        assertNotNull(ValidateUtil.kiemTraMaSv(null));
        assertNotNull(ValidateUtil.kiemTraMaSv("   "));
    }

    // ===================== kiemTraHoTen =====================

    @Test
    public void hoTen_haiTuTroLenCoDauTiengViet_hopLe() {
        assertNull(ValidateUtil.kiemTraHoTen(tenHopLe));
        assertNull(ValidateUtil.kiemTraHoTen("  Nguyễn   Văn   An  "));
    }

    @Test
    public void hoTen_chiMotTu_baoLoi() {
        assertEquals("Họ tên phải có ít nhất hai từ",
                ValidateUtil.kiemTraHoTen("Duy"));
    }

    @Test
    public void hoTen_chuaChuSo_baoLoi() {
        assertEquals("Họ tên không được chứa chữ số",
                ValidateUtil.kiemTraHoTen("Bùi Quang Duy 2"));
    }

    @Test
    public void hoTen_nullHoacRong_baoLoiTrong() {
        assertNotNull(ValidateUtil.kiemTraHoTen(null));
        assertNotNull(ValidateUtil.kiemTraHoTen(""));
    }

    // ===================== kiemTraEmail =====================

    @Test
    public void email_boTrongHoacNull_chapNhan() {
        assertNull(ValidateUtil.kiemTraEmail(""));
        assertNull(ValidateUtil.kiemTraEmail("   "));
        assertNull(ValidateUtil.kiemTraEmail(null));
    }

    @Test
    public void email_dungDinhDang_hopLe() {
        assertNull(ValidateUtil.kiemTraEmail("duy.bq@vhu.edu.vn"));
    }

    @Test
    public void email_thieuKyTuAHoacDungDau_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraEmail("duy.bqvhu.edu.vn"));
        assertNotNull(ValidateUtil.kiemTraEmail("@vhu.edu.vn"));
    }

    @Test
    public void email_haiKyTuAHoacMienSai_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraEmail("a@b@vhu.edu.vn"));
        assertNotNull(ValidateUtil.kiemTraEmail("duy@vhu"));
        assertNotNull(ValidateUtil.kiemTraEmail("duy@.vhu.vn"));
        assertNotNull(ValidateUtil.kiemTraEmail("duy@vhu.vn."));
    }

    // ===================== kiemTraDiem & docDiem =====================

    @Test
    public void diem_dauPhayVaGiaTriBien0Den10_hopLe() {
        assertNull(ValidateUtil.kiemTraDiem("0"));
        assertNull(ValidateUtil.kiemTraDiem("10"));
        assertNull(ValidateUtil.kiemTraDiem("8,75"));
        assertEquals(8.75, ValidateUtil.docDiem("8,75"), 0.001);
    }

    @Test
    public void diem_ngoaiBien0Va10_baoLoiKhoang() {
        assertEquals("Điểm phải trong khoảng 0–10", ValidateUtil.kiemTraDiem("-0.01"));
        assertEquals("Điểm phải trong khoảng 0–10", ValidateUtil.kiemTraDiem("10.01"));
    }

    @Test
    public void diem_khongPhaiSo_baoLoi() {
        assertEquals("Điểm phải là số", ValidateUtil.kiemTraDiem("tám"));
    }

    @Test
    public void diem_rongHoacNull_baoLoiTrong() {
        assertEquals("Chưa nhập điểm", ValidateUtil.kiemTraDiem(null));
        assertEquals("Chưa nhập điểm", ValidateUtil.kiemTraDiem("   "));
    }

    @Test
    public void docDiem_duLieuSai_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class, () -> ValidateUtil.docDiem("tám"));
        assertThrows(IllegalArgumentException.class, () -> ValidateUtil.docDiem("12"));
    }
}
