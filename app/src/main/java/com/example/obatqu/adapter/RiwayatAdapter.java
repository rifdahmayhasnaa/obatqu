package com.example.obatqu.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.obatqu.R;
import com.example.obatqu.model.RiwayatKonsumsi;
import java.util.List;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {
    private List<RiwayatKonsumsi> riwayatList;
    private Context context;

    public RiwayatAdapter(List<RiwayatKonsumsi> riwayatList, Context context) {
        this.riwayatList = riwayatList;
        this.context = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        RiwayatKonsumsi riwayat = riwayatList.get(position);

        holder.tvNamaObat.setText(riwayat.getNamaObat());
        holder.tvTanggal.setText(formatTanggal(riwayat.getTanggal()));
        holder.tvJam.setText(riwayat.getJamKonsumsi());
        holder.tvDosis.setText(riwayat.getDosis());
        holder.tvSisa.setText(String.valueOf(riwayat.getSisaKonsumsi()));
    }

    private String formatTanggal(String tanggal) {
        try {
            String[] parts = tanggal.split("/");
            if (parts.length == 3) {
                return parts[0] + "/" + parts[1] + "/" + parts[2];
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tanggal;
    }

    @Override
    public int getItemCount() {
        return riwayatList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaObat, tvTanggal, tvJam, tvDosis, tvSisa;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNamaObat = itemView.findViewById(R.id.tv_nama_obat);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal);
            tvJam = itemView.findViewById(R.id.tv_jam);
            tvDosis = itemView.findViewById(R.id.tv_dosis);
            tvSisa = itemView.findViewById(R.id.tv_sisa);
        }
    }
}