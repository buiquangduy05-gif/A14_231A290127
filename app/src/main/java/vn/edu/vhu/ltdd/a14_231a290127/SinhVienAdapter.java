package vn.edu.vhu.ltdd.a14_231a290127;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter hiển thị danh sách sinh viên trên RecyclerView.
 * Sinh viên thực hiện: Bùi Quang Duy - MSSV: 231A290127.
 */
public class SinhVienAdapter extends RecyclerView.Adapter<SinhVienAdapter.SvViewHolder> {

    public interface OnSuKien {
        void onBam(SinhVien sv);
        void onBamGiu(SinhVien sv);
    }

    static class SvViewHolder extends RecyclerView.ViewHolder {
        final TextView tvHoTen, tvMaLop, tvDiem, tvXepLoai, tvEmail;

        SvViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHoTen = itemView.findViewById(R.id.tvHoTen);
            tvMaLop = itemView.findViewById(R.id.tvMaLop);
            tvDiem = itemView.findViewById(R.id.tvDiem);
            tvXepLoai = itemView.findViewById(R.id.tvXepLoai);
            tvEmail = itemView.findViewById(R.id.tvEmail);
        }
    }

    private final List<SinhVien> danhSach;
    private final OnSuKien suKien;

    public SinhVienAdapter(List<SinhVien> danhSach, OnSuKien suKien) {
        this.danhSach = danhSach;
        this.suKien = suKien;
    }

    @NonNull
    @Override
    public SvViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sinh_vien, parent, false);
        return new SvViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SvViewHolder holder, int position) {
        SinhVien sv = danhSach.get(position);
        holder.tvHoTen.setText(sv.getHoTen());

        String lop = (sv.getLop() == null || sv.getLop().trim().isEmpty())
                ? "Chưa rõ lớp" : sv.getLop().trim();
        holder.tvMaLop.setText(sv.getMaSv() + " · " + lop);

        holder.tvDiem.setText(sv.diemHienThi());
        holder.tvXepLoai.setText(sv.xepLoaiHienThi());
        int mauDiem = sv.getDiem() >= 5.0 ? 0xFF157A45 : 0xFFC53030;
        holder.tvDiem.setTextColor(mauDiem);
        holder.tvXepLoai.setTextColor(mauDiem);

        if (sv.getEmail() == null || sv.getEmail().trim().isEmpty()) {
            holder.tvEmail.setVisibility(View.GONE);
        } else {
            holder.tvEmail.setVisibility(View.VISIBLE);
            holder.tvEmail.setText(sv.getEmail());
        }

        holder.itemView.setOnClickListener(v -> {
            int vt = holder.getBindingAdapterPosition();
            if (vt != RecyclerView.NO_POSITION && suKien != null) {
                suKien.onBam(danhSach.get(vt));
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int vt = holder.getBindingAdapterPosition();
            if (vt != RecyclerView.NO_POSITION && suKien != null) {
                suKien.onBamGiu(danhSach.get(vt));
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return danhSach.size();
    }
}
