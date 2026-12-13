package vn.edu.vhu.ltdd.a14_231a290127;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Kiểm thử đơn vị (Unit Test trên JVM) cho lớp DiemUtil.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Bao gồm đầy đủ: ca thường, ca giá trị biên, ca rỗng/null/dữ liệu bẩn, và ca ném ngoại lệ.
 */
public class DiemUtilTest {

    private static final double SAI_SO = 0.001;

    // ===================== trungBinhCoTrongSo =====================

    @Test
    public void trungBinh_truongHopThuong_tinhDung() {
        double[] diem = {8.0, 6.0};
        double[] ts = {0.3, 0.7};
        assertEquals(6.6, DiemUtil.trungBinhCoTrongSo(diem, ts), SAI_SO);
    }

    @Test
    public void trungBinh_trongSoKhongCong1_vanChiaVaLamTronDung() {
        double[] diem = {10.0, 7.0, 8.0};
        double[] ts = {2, 1, 3};
        // (20 + 7 + 24) / 6 = 51 / 6 = 8.5
        assertEquals(8.5, DiemUtil.trungBinhCoTrongSo(diem, ts), SAI_SO);
    }

    @Test
    public void trungBinh_giaTriBien0Va10_tinhChinhXac() {
        assertEquals(0.0, DiemUtil.trungBinhCoTrongSo(new double[]{0.0, 0.0}, new double[]{1, 2}), SAI_SO);
        assertEquals(10.0, DiemUtil.trungBinhCoTrongSo(new double[]{10.0, 10.0}, new double[]{1, 2}), SAI_SO);
    }

    @Test
    public void trungBinh_mangNull_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(null, new double[]{1.0}));
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{8.0}, null));
    }

    @Test
    public void trungBinh_mangRong_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{}, new double[]{}));
    }

    @Test
    public void trungBinh_haiMangKhacDoDai_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{8.0}, new double[]{1.0, 2.0}));
    }

    @Test
    public void trungBinh_tongTrongSoBang0HoacAm_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{7.0, 8.0}, new double[]{0.0, 0.0}));
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{7.0, 8.0}, new double[]{1.0, -0.5}));
    }

    // ===================== trungBinhDanhSach =====================

    @Test
    public void trungBinhDanhSach_coPhanTuNull_boQuaNullTinhDung() {
        List<Double> ds = Arrays.asList(8.8, null, 7.5, 6.5, 4.5);
        // (8.8 + 7.5 + 6.5 + 4.5) / 4 = 27.3 / 4 = 6.825 -> làm tròn 6.83
        assertEquals(6.83, DiemUtil.trungBinhDanhSach(ds), SAI_SO);
    }

    @Test
    public void trungBinhDanhSach_rongHoacNull_traVe0() {
        assertEquals(0.0, DiemUtil.trungBinhDanhSach(null), SAI_SO);
        assertEquals(0.0, DiemUtil.trungBinhDanhSach(Collections.emptyList()), SAI_SO);
        assertEquals(0.0, DiemUtil.trungBinhDanhSach(Arrays.asList(null, null)), SAI_SO);
    }

    // ===================== xepLoai =====================

    @Test
    public void xepLoai_giaTriBienTungMoc_dungNhan() {
        assertEquals("Xuất sắc", DiemUtil.xepLoai(10.0));
        assertEquals("Xuất sắc", DiemUtil.xepLoai(9.0));
        assertEquals("Giỏi", DiemUtil.xepLoai(8.99));
        assertEquals("Giỏi", DiemUtil.xepLoai(8.0));
        assertEquals("Khá", DiemUtil.xepLoai(7.99));
        assertEquals("Khá", DiemUtil.xepLoai(7.0));
        assertEquals("Trung bình", DiemUtil.xepLoai(6.99));
        assertEquals("Trung bình", DiemUtil.xepLoai(5.0));
        assertEquals("Yếu", DiemUtil.xepLoai(4.99));
        assertEquals("Yếu", DiemUtil.xepLoai(0.0));
    }

    @Test
    public void xepLoai_ngoaiKhoang0Den10_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class, () -> DiemUtil.xepLoai(-0.01));
        assertThrows(IllegalArgumentException.class, () -> DiemUtil.xepLoai(10.01));
        assertThrows(IllegalArgumentException.class, () -> DiemUtil.xepLoai(Double.NaN));
    }

    // ===================== demDat & tiLeDat =====================

    @Test
    public void demDat_bienMoc5VaCoNull_demChinhXac() {
        List<Double> ds = new ArrayList<>(Arrays.asList(5.0, 4.99, null, 8.8, 0.0));
        assertEquals(2, DiemUtil.demDat(ds));
    }

    @Test
    public void demDat_danhSachNullHoacRong_traVe0() {
        assertEquals(0, DiemUtil.demDat(null));
        assertEquals(0, DiemUtil.demDat(new ArrayList<>()));
    }

    @Test
    public void tiLeDat_khongBiCatPhanThapPhanKhiChia() {
        // 1 sinh viên đạt / 3 sinh viên = 33.333...% -> làm tròn 33.3
        List<Double> ds = Arrays.asList(8.5, 4.0, 4.9);
        assertEquals(33.3, DiemUtil.tiLeDat(ds), SAI_SO);
    }

    @Test
    public void tiLeDat_bien0PhanTramVa100PhanTram_dungGiaTri() {
        assertEquals(0.0, DiemUtil.tiLeDat(Arrays.asList(1.0, 4.99)), SAI_SO);
        assertEquals(100.0, DiemUtil.tiLeDat(Arrays.asList(5.0, 10.0)), SAI_SO);
    }

    @Test
    public void tiLeDat_danhSachNullHoacRong_traVe0KhongChiaCho0() {
        assertEquals(0.0, DiemUtil.tiLeDat(null), SAI_SO);
        assertEquals(0.0, DiemUtil.tiLeDat(new ArrayList<>()), SAI_SO);
    }
}
