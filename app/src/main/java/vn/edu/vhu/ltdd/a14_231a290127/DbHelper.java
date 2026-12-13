package vn.edu.vhu.ltdd.a14_231a290127;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

/**
 * Quản lý khởi tạo và nâng cấp cơ sở dữ liệu SQLite.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 */
public class DbHelper extends SQLiteOpenHelper {

    private static final String TAG = "A14_231A290127";

    public static final String DB_NAME = "quanlysv.db";
    public static final int DB_VERSION = 2;

    public static final String TABLE = "sinh_vien";
    public static final String COL_ID = "id";
    public static final String COL_MA_SV = "ma_sv";
    public static final String COL_HO_TEN = "ho_ten";
    public static final String COL_LOP = "lop";
    public static final String COL_DIEM = "diem";
    public static final String COL_EMAIL = "email";

    private static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_MA_SV + " TEXT NOT NULL UNIQUE, " +
            COL_HO_TEN + " TEXT NOT NULL, " +
            COL_LOP + " TEXT, " +
            COL_DIEM + " REAL DEFAULT 0, " +
            COL_EMAIL + " TEXT)";

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.i(TAG, "onCreate: khởi tạo bảng " + TABLE + " (phiên bản " + DB_VERSION + ")");
        db.execSQL(SQL_CREATE);
        themDuLieuMau(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onUpgrade CSDL từ bản " + oldVersion + " lên bản " + newVersion);
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EMAIL + " TEXT");
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onDowngrade CSDL từ bản " + oldVersion + " về bản " + newVersion + ": tạo lại bảng");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void themDuLieuMau(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE + " (" + COL_MA_SV + ", " + COL_HO_TEN
                + ", " + COL_LOP + ", " + COL_DIEM + ", " + COL_EMAIL + ") VALUES "
                + "('2310290127', 'Bùi Quang Duy', 'CNTT K23', 8.8, 'duy.bq@vhu.edu.vn'), "
                + "('2201234567', 'Nguyễn Văn An', 'CNTT K22', 7.5, 'an.nv@vhu.edu.vn'), "
                + "('2201234568', 'Trần Thị Bình', 'CNTT K22', 6.5, 'binh.tt@vhu.edu.vn'), "
                + "('2201234569', 'Lê Hoàng Nam', 'CNTT K23', 4.5, null)");
        Log.d(TAG, "themDuLieuMau: đã chèn 4 bản ghi mẫu khởi tạo");
    }
}
