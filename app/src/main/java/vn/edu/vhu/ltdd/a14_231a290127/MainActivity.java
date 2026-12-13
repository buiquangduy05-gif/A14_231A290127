package vn.edu.vhu.ltdd.a14_231a290127;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình chính Quản lý Sinh viên (Lab A14 - Gỡ lỗi, Kiểm thử & Đóng gói).
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 *
 * Mọi phép tính thống kê (điểm TB, xếp loại, số đạt, tỉ lệ đạt) đều gọi sang DiemUtil.
 */
public class MainActivity extends AppCompatActivity implements SinhVienAdapter.OnSuKien {

    private static final String TAG = "A14_231A290127";
    private static final String STATE_TU_KHOA = "state_tu_khoa";
    private static final String STATE_KIEU_SAP_XEP = "state_kieu_sap_xep";

    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private SinhVienAdapter adapter;

    private RecyclerView rv;
    private TextView tvTrong, tvThongKe;

    private String tuKhoa = "";
    private int kieuSapXep = SinhVienDao.SX_HO_TEN;

    private final ActivityResultLauncher<Intent> moForm =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), kq -> {
                if (kq.getResultCode() == RESULT_OK) {
                    napLai();
                    Snackbar.make(rv, R.string.da_luu, Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            tuKhoa = savedInstanceState.getString(STATE_TU_KHOA, "");
            kieuSapXep = savedInstanceState.getInt(STATE_KIEU_SAP_XEP, SinhVienDao.SX_HO_TEN);
            Log.d(TAG, "Khôi phục trạng thái xoay màn hình: tuKhoa=\"" + tuKhoa + "\", kieuSapXep=" + kieuSapXep);
        }

        setSupportActionBar(findViewById(R.id.toolbar));

        dao = new SinhVienDao(this);

        rv = findViewById(R.id.rvSinhVien);
        tvTrong = findViewById(R.id.tvTrong);
        tvThongKe = findViewById(R.id.tvThongKe);
        FloatingActionButton fab = findViewById(R.id.fabThem);

        adapter = new SinhVienAdapter(danhSach, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> moForm.launch(FormActivity.intentThemMoi(this)));

        napLai();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_TU_KHOA, tuKhoa);
        outState.putInt(STATE_KIEU_SAP_XEP, kieuSapXep);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem mTim = menu.findItem(R.id.action_tim);
        SearchView sv = (SearchView) mTim.getActionView();
        if (sv != null) {
            sv.setQueryHint(getString(R.string.goi_y_tim));
            if (tuKhoa != null && !tuKhoa.isEmpty()) {
                mTim.expandActionView();
                sv.setQuery(tuKhoa, false);
                sv.clearFocus();
            }
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    tuKhoa = (newText == null) ? "" : newText;
                    Log.d(TAG, "Tìm kiếm từ khóa: \"" + tuKhoa + "\"");
                    napLai();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sx_ten) {
            kieuSapXep = SinhVienDao.SX_HO_TEN;
            napLai();
            return true;
        } else if (id == R.id.action_sx_diem) {
            kieuSapXep = SinhVienDao.SX_DIEM_GIAM;
            napLai();
            return true;
        } else if (id == R.id.action_sx_ma) {
            kieuSapXep = SinhVienDao.SX_MA_SV;
            napLai();
            return true;
        } else if (id == R.id.action_xoa_het) {
            hoiXoaHet();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBam(SinhVien sv) {
        moForm.launch(FormActivity.intentSua(this, sv));
    }

    @Override
    public void onBamGiu(SinhVien sv) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_noi_dung, sv.getHoTen()))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa, (d, w) -> xoaCoHoanTac(sv))
                .show();
    }

    private void xoaCoHoanTac(SinhVien sv) {
        int soDong = dao.xoa(sv.getId());
        Log.i(TAG, "xoaCoHoanTac: id=" + sv.getId() + ", maSv=" + sv.getMaSv() + " -> " + soDong + " dòng");
        napLai();

        Snackbar.make(rv, getString(R.string.da_xoa, sv.getHoTen()), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    SinhVien lai = new SinhVien(sv.getMaSv(), sv.getHoTen(),
                            sv.getLop(), sv.getDiem(), sv.getEmail());
                    dao.themMoi(lai);
                    Log.i(TAG, "Hoàn tác xóa sinh viên: maSv=" + sv.getMaSv());
                    napLai();
                })
                .show();
    }

    private void hoiXoaHet() {
        if (danhSach.isEmpty()) {
            Snackbar.make(rv, R.string.khong_co_gi_de_xoa, Snackbar.LENGTH_SHORT).show();
            return;
        }
        final int soLuong = danhSach.size();
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_het_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_het_noi_dung, soLuong))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa_het_nut, (d, w) -> {
                    List<Long> ids = new ArrayList<>();
                    for (SinhVien sv : danhSach) {
                        ids.add(sv.getId());
                    }
                    int n = dao.xoaNhieu(ids);
                    napLai();
                    Snackbar.make(rv, getString(R.string.da_xoa_n, n), Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    /**
     * Nạp lại danh sách sinh viên và tính thống kê qua DiemUtil.
     * Gợi ý gỡ lỗi (Phần 1.2): đặt BREAKPOINT tại dòng tvThongKe.setText(...) bên dưới,
     * chạy chế độ Debug để quan sát tb, loai, soDat, tiLe trong cửa sổ Variables.
     */
    private void napLai() {
        List<SinhVien> moi = dao.danhSach(tuKhoa, kieuSapXep);
        danhSach.clear();
        danhSach.addAll(moi);
        adapter.notifyDataSetChanged();

        boolean trong = danhSach.isEmpty();
        tvTrong.setVisibility(trong ? View.VISIBLE : View.GONE);
        rv.setVisibility(trong ? View.GONE : View.VISIBLE);
        tvTrong.setText(tuKhoa.isEmpty() ? R.string.chua_co_du_lieu : R.string.khong_tim_thay);

        // Tính thống kê bằng lớp logic thuần DiemUtil
        List<Double> dsDiem = new ArrayList<>();
        for (SinhVien sv : danhSach) {
            dsDiem.add(sv.getDiem());
        }
        double tb = DiemUtil.trungBinhDanhSach(dsDiem);
        String loai = dsDiem.isEmpty() ? "-" : DiemUtil.xepLoai(tb);
        int soDat = DiemUtil.demDat(dsDiem);
        double tiLe = DiemUtil.tiLeDat(dsDiem);

        // Đặt BREAKPOINT tại dòng dưới để chụp màn hình Variables (tb, loai, soDat, tiLe)
        tvThongKe.setText(String.format(Locale.US,
                "Tổng: %d  ·  TB: %.2f (%s)  ·  Đạt: %.1f%% (%d/%d)",
                dsDiem.size(), tb, loai, tiLe, soDat, dsDiem.size()));

        Log.d(TAG, "napLai: soLuong=" + dsDiem.size() + ", tb=" + tb
                + ", loai=" + loai + ", tiLeDat=" + tiLe + "%");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.dong();
    }
}
