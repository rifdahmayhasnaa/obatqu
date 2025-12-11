package com.example.obatqu.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.obatqu.R;
import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.model.notifikasi;
import com.example.obatqu.service.NotificationService;

import java.util.List;

public class NotifikasiAdapter extends RecyclerView.Adapter<NotifikasiAdapter.ViewHolder> {

    private List<notifikasi> notifikasiList;
    private Context context;
    private DatabaseHelper dbHelper;

    public NotifikasiAdapter(List<notifikasi> notifikasiList, Context context) {
        this.notifikasiList = notifikasiList;
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notifikasi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        notifikasi item = notifikasiList.get(position);

        // Set data
        holder.tvNamaObat.setText(item.getNamaObat());
        holder.tvJam.setText("🕐 Jam: " + item.getJamNotifikasi());
        holder.switchAktif.setChecked(item.isStatusAktif());

        // 🔥 SET TEXT ON/OFF BERDASARKAN STATUS AWAL
        updateStatusText(holder, item.isStatusAktif());

        // 🔥 HAPUS LISTENER LAMA (PENTING!)
        holder.switchAktif.setOnCheckedChangeListener(null);

        // 🔥 SET LISTENER BARU
        holder.switchAktif.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Update status text dengan animasi
            updateStatusTextWithAnimation(holder, isChecked);

            // Update status di object
            item.setStatusAktif(isChecked);

            // Update ke database
            boolean updateSuccess = dbHelper.updateNotifikasiStatus(item.getId(), isChecked);

            if (updateSuccess) {
                // Set atau cancel alarm
                if (isChecked) {
                    NotificationService.setAlarm(context, item);
                    Toast.makeText(context, "✓ Notifikasi diaktifkan", Toast.LENGTH_SHORT).show();
                } else {
                    NotificationService.cancelAlarm(context, item);
                    Toast.makeText(context, "✓ Notifikasi dinonaktifkan", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "❌ Gagal update status", Toast.LENGTH_SHORT).show();
                // Rollback switch position
                holder.switchAktif.setChecked(!isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifikasiList.size();
    }

    // 🔥 METHOD: UPDATE TEXT ON/OFF (TANPA ANIMASI)
    private void updateStatusText(ViewHolder holder, boolean isChecked) {
        if (isChecked) {
            holder.tvStatus.setText("ON");
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50")); // Hijau
        } else {
            holder.tvStatus.setText("OFF");
            holder.tvStatus.setTextColor(Color.parseColor("#F44336")); // Merah
        }
    }

    // 🔥 METHOD: UPDATE TEXT ON/OFF (DENGAN ANIMASI)
    private void updateStatusTextWithAnimation(ViewHolder holder, boolean isChecked) {
        // Fade out
        holder.tvStatus.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction(() -> {
                    // Update text dan warna
                    if (isChecked) {
                        holder.tvStatus.setText("ON");
                        holder.tvStatus.setTextColor(Color.parseColor("#4CAF50")); // Hijau
                    } else {
                        holder.tvStatus.setText("OFF");
                        holder.tvStatus.setTextColor(Color.parseColor("#F44336")); // Merah
                    }

                    // Fade in
                    holder.tvStatus.animate()
                            .alpha(1f)
                            .setDuration(150)
                            .start();
                })
                .start();
    }

    // 🔥 VIEWHOLDER CLASS
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaObat, tvJam, tvStatus;
        Switch switchAktif;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaObat = itemView.findViewById(R.id.tv_nama_obat);
            tvJam = itemView.findViewById(R.id.tv_jam);
            tvStatus = itemView.findViewById(R.id.tv_status);
            switchAktif = itemView.findViewById(R.id.switch_aktif);
        }
    }

    // 🔥 METHOD: REFRESH DATA
    public void refreshData(List<notifikasi> newList) {
        this.notifikasiList = newList;
        notifyDataSetChanged();
    }
}