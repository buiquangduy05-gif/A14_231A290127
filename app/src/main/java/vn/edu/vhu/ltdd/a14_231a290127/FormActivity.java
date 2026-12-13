package vn.edu.vhu.ltdd.a14_231a290127;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Màn hình biểu mẫu dùng chung cho Thêm mới và Cập nhật sinh viên.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Toàn bộ quy tắc kiểm tra dữ liệu đã được tách sang lớp thuần ValidateUtil
 * để kiểm thử độc lập bằng JUnit trên máy tính.
 */
public class FormActivity extends AppCompatActivity {

    private static final String TAG = "A14_231A290127";
    public static final String EXTRA_SINH_VIEN = "extra_sinh_vien";

    public static Intent intentThemMoi(Context ctx) {
        return new Intent(ctx, FormActivity.class);
    }

    public static Intent intentSua(Context ctx, SinhVien sv) {
        Intent i = new Intent(ctx, FormActivity.class);
        i.putExtra(EXTRA_SINH_VIEN, sv);
        return i;
    }

    private SinhVienDao dao;
    private SinhVien dangSua;

    private EditText edtMaSv, edtHoTen, edtLop, edtDiem, edtEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_form);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.form_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        dao = new SinhVienDao(this);

        edtMaSv = findViewById(R.id.edtMaSv);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtLop = findViewById(R.id.edtLop);
        edtDiem = findViewById(R.id.edtDiem);
        edtEmail = findViewById(R.id.edtEmail);
        TextView tvTieuDe = findViewById(R.id.tvTieuDe);
        Button btnLuu = findViewById(R.id.btnLuu);
        Button btnHuy = findViewById(R.id.btnHuy);

        Object nhan = getIntent().getSerializableExtra(EXTRA_SINH_VIEN);
        if (nhan instanceof SinhVien) {
            dangSua = (SinhVien) nhan;
            tvTieuDe.setText(R.string.tieu_de_sua);
            btnLuu.setText(R.string.nut_cap_nhat);
            dienLenMan(dangSua);
            Log.d(TAG, "Mở FormActivity chế độ SỬA: id=" + dangSua.getId() + ", maSv=" + dangSua.getMaSv());
        } else {
            tvTieuDe.setText(R.string.tieu_de_them);
            btnLuu.setText(R.string.nut_them);
            Log.d(TAG, "Mở FormActivity chế độ THÊM MỚI");
        }

        btnLuu.setOnClickListener(v -> luu());
        btnHuy.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void dienLenMan(SinhVien sv) {
        edtMaSv.setText(sv.getMaSv());
        edtHoTen.setText(sv.getHoTen());
        edtLop.setText(sv.getLop() == null ? "" : sv.getLop());
        edtDiem.setText(sv.diemHienThi());
        edtEmail.setText(sv.getEmail() == null ? "" : sv.getEmail());
    }

    private void luu() {
        String maSvRaw = edtMaSv.getText().toString();
        String hoTenRaw = edtHoTen.getText().toString();
        String lopRaw = edtLop.getText().toString();
        String diemRaw = edtDiem.getText().toString();
        String emailRaw = edtEmail.getText().toString();

        Log.d(TAG, "luu() dữ liệu nhập: maSv=\"" + maSvRaw + "\", hoTen=\"" + hoTenRaw
                + "\", diem=\"" + diemRaw + "\", email=\"" + emailRaw + "\"");

        // 1. Gọi ValidateUtil (logic thuần đã được unit test)
        String loiMa = ValidateUtil.kiemTraMaSv(maSvRaw);
        if (loiMa != null) {
            Log.w(TAG, "Dữ liệu mã SV không hợp lệ: " + loiMa);
            baoLoi(edtMaSv, loiMa);
            return;
        }

        String loiTen = ValidateUtil.kiemTraHoTen(hoTenRaw);
        if (loiTen != null) {
            Log.w(TAG, "Dữ liệu họ tên không hợp lệ: " + loiTen);
            baoLoi(edtHoTen, loiTen);
            return;
        }

        String loiDiem = ValidateUtil.kiemTraDiem(diemRaw);
        if (loiDiem != null) {
            Log.w(TAG, "Dữ liệu điểm không hợp lệ: " + loiDiem + " (nhập=\"" + diemRaw + "\")");
            baoLoi(edtDiem, loiDiem);
            return;
        }

        String loiEmail = ValidateUtil.kiemTraEmail(emailRaw);
        if (loiEmail != null) {
            Log.w(TAG, "Dữ liệu email không hợp lệ: " + loiEmail);
            baoLoi(edtEmail, loiEmail);
            return;
        }

        String maSv = maSvRaw.trim();
        String hoTen = ValidateUtil.chuanHoaKhoangTrang(hoTenRaw);
        String lop = ValidateUtil.chuanHoaKhoangTrang(lopRaw);
        double diem = ValidateUtil.docDiem(diemRaw);
        String emailLuu = emailRaw.trim().isEmpty() ? null : emailRaw.trim();

        long idHienTai = (dangSua == null) ? -1 : dangSua.getId();
        if (dao.trungMaSv(maSv, idHienTai)) {
            Log.w(TAG, "Trùng mã sinh viên trong CSDL: " + maSv);
            baoLoi(edtMaSv, getString(R.string.loi_ma_trung));
            return;
        }

        if (dangSua == null) {
            SinhVien moi = new SinhVien(maSv, hoTen, lop, diem, emailLuu);
            long id = dao.themMoi(moi);
            if (id == -1) {
                baoLoi(edtMaSv, getString(R.string.loi_ghi_csdl));
                return;
            }
        } else {
            dangSua.setMaSv(maSv);
            dangSua.setHoTen(hoTen);
            dangSua.setLop(lop);
            dangSua.setDiem(diem);
            dangSua.setEmail(emailLuu);
            int soDong = dao.capNhat(dangSua);
            if (soDong <= 0) {
                baoLoi(edtMaSv, getString(R.string.loi_khong_con));
                return;
            }
        }

        setResult(RESULT_OK);
        finish();
    }

    private void baoLoi(EditText o, String thongBao) {
        o.setError(thongBao);
        o.requestFocus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.dong();
    }
}
