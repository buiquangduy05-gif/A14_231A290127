package vn.edu.vhu.ltdd.a14_231a290127;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp truy xuất dữ liệu (DAO) cho bảng sinh_vien: CRUD + tìm kiếm + sắp xếp.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 */
public class SinhVienDao {

    private static final String TAG = "A14_231A290127";

    public static final int SX_HO_TEN = 0;
    public static final int SX_DIEM_GIAM = 1;
    public static final int SX_MA_SV = 2;

    private final DbHelper helper;

    public SinhVienDao(Context context) {
        this.helper = new DbHelper(context.getApplicationContext());
    }

    public long themMoi(SinhVien sv) {
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            long id = db.insert(DbHelper.TABLE, null, toContentValues(sv));
            if (id != -1) {
                sv.setId(id);
                Log.i(TAG, "themMoi thành công: id=" + id + ", maSv=" + sv.getMaSv());
            } else {
                Log.w(TAG, "themMoi thất bại (có thể trùng mã): maSv=" + sv.getMaSv());
            }
            return id;
        } catch (SQLiteException e) {
            Log.e(TAG, "Lỗi SQLite khi thêm sinh viên maSv=" + sv.getMaSv(), e);
            return -1;
        }
    }

    public List<SinhVien> danhSach(String tuKhoa, int kieuSapXep) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String dieuKien = null;
        String[] thamSo = null;

        if (!TextUtils.isEmpty(tuKhoa)) {
            dieuKien = DbHelper.COL_HO_TEN + " LIKE ? OR "
                    + DbHelper.COL_MA_SV + " LIKE ? OR "
                    + DbHelper.COL_LOP + " LIKE ?";
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo = new String[]{mau, mau, mau};
        }

        Cursor c = db.query(DbHelper.TABLE, null, dieuKien, thamSo,
                null, null, cotSapXep(kieuSapXep));
        try {
            return docTatCa(c);
        } finally {
            c.close();
        }
    }

    public List<SinhVien> tatCa() {
        return danhSach(null, SX_HO_TEN);
    }

    public SinhVien layTheoId(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, null,
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);
        try {
            List<SinhVien> ds = docTatCa(c);
            return ds.isEmpty() ? null : ds.get(0);
        } finally {
            c.close();
        }
    }

    public boolean trungMaSv(String maSv, long idDangSua) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, new String[]{DbHelper.COL_ID},
                DbHelper.COL_MA_SV + " = ? AND " + DbHelper.COL_ID + " <> ?",
                new String[]{maSv, String.valueOf(idDangSua)},
                null, null, null);
        try {
            return c.getCount() > 0;
        } finally {
            c.close();
        }
    }

    public int capNhat(SinhVien sv) {
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            int soDong = db.update(DbHelper.TABLE, toContentValues(sv),
                    DbHelper.COL_ID + " = ?", new String[]{String.valueOf(sv.getId())});
            Log.i(TAG, "capNhat id=" + sv.getId() + " -> " + soDong + " dòng");
            return soDong;
        } catch (SQLiteException e) {
            Log.e(TAG, "Lỗi SQLite khi cập nhật sinh viên id=" + sv.getId(), e);
            return -1;
        }
    }

    public int xoa(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int soDong = db.delete(DbHelper.TABLE, DbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        Log.d(TAG, "xoa id=" + id + " -> " + soDong + " dòng");
        return soDong;
    }

    public int xoaNhieu(List<Long> dsId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int tong = 0;
        db.beginTransaction();
        try {
            for (Long id : dsId) {
                tong += db.delete(DbHelper.TABLE, DbHelper.COL_ID + " = ?",
                        new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
            Log.i(TAG, "xoaNhieu hoàn tất trong transaction: đã xóa " + tong + " dòng");
        } catch (SQLiteException e) {
            Log.e(TAG, "Lỗi SQLite trong xoaNhieu, hủy giao dịch", e);
        } finally {
            db.endTransaction();
        }
        return tong;
    }

    public void dong() {
        helper.close();
    }

    private ContentValues toContentValues(SinhVien sv) {
        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_MA_SV, sv.getMaSv());
        v.put(DbHelper.COL_HO_TEN, sv.getHoTen());
        v.put(DbHelper.COL_LOP, sv.getLop());
        v.put(DbHelper.COL_DIEM, sv.getDiem());
        v.put(DbHelper.COL_EMAIL, sv.getEmail());
        return v;
    }

    private String cotSapXep(int kieu) {
        switch (kieu) {
            case SX_DIEM_GIAM: return DbHelper.COL_DIEM + " DESC";
            case SX_MA_SV:     return DbHelper.COL_MA_SV + " ASC";
            case SX_HO_TEN:
            default:           return DbHelper.COL_HO_TEN + " COLLATE NOCASE ASC";
        }
    }

    private List<SinhVien> docTatCa(Cursor c) {
        List<SinhVien> ds = new ArrayList<>();
        int iId = c.getColumnIndexOrThrow(DbHelper.COL_ID);
        int iMa = c.getColumnIndexOrThrow(DbHelper.COL_MA_SV);
        int iTen = c.getColumnIndexOrThrow(DbHelper.COL_HO_TEN);
        int iLop = c.getColumnIndexOrThrow(DbHelper.COL_LOP);
        int iDiem = c.getColumnIndexOrThrow(DbHelper.COL_DIEM);
        int iMail = c.getColumnIndexOrThrow(DbHelper.COL_EMAIL);
        while (c.moveToNext()) {
            ds.add(new SinhVien(
                    c.getLong(iId),
                    c.getString(iMa),
                    c.getString(iTen),
                    c.getString(iLop),
                    c.getDouble(iDiem),
                    c.isNull(iMail) ? null : c.getString(iMail)));
        }
        return ds;
    }
}
