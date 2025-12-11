package com.example.obatqu.adapter;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import com.example.obatqu.R;
import com.example.obatqu.model.obat;
import com.example.obatqu.model.notifikasi;
import com.example.obatqu.database.DatabaseHelper;
import com.example.obatqu.receiver.NotificationReceiver;
import java.util.List;

public class ObatAdapter extends RecyclerView.Adapter<ObatAdapter.ViewHolder> {
    private List<obat> obatList;
    private Context context;
    private DatabaseHelper dbHelper;
    private AlarmManager alarmManager;

    public ObatAdapter(List<obat> obatList, Context context) {
        this.obatList = obatList;
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
        this.alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_obat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        obat obat = obatList.get(position);

        holder.tvNamaObat.setText(obat.getNamaObat());
        holder.tvBentuk.setText("Bentuk: " + obat.getBentukObat());
        holder.tvDosis.setText("Dosis: " + obat.getDosis());
        holder.tvJam.setText("Jam: " + obat.getJamMinum());
        holder.tvFrekuensi.setText("Frekuensi: " + obat.getFrekuensi());

        holder.btnHapus.setOnClickListener(v -> hapusObat(obat, position));
    }

    private void hapusObat(obat obat, int position) {
        try {
            // Get all notifikasi yang terkait dengan obat ini
            List<notifikasi> notifikasiList = dbHelper.getAllNotifikasi();

            for (notifikasi notifikasi : notifikasiList) {
                if (notifikasi.getObatId() == obat.getId()) {
                    // Cancel alarm untuk notifikasi ini
                    cancelAlarm(notifikasi);
                }
            }

            // Hapus obat (cascade delete akan otomatis hapus notifikasi)
            dbHelper.deleteObat(obat.getId());

            obatList.remove(position);
            notifyItemRemoved(position);

            Toast.makeText(context, "✓ Obat & notifikasi terkait dihapus", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelAlarm(notifikasi notifikasi) {
        try {
            Intent intent = new Intent(context, NotificationReceiver.class);
            intent.setAction("com.example.obatqu.ALARM_" + notifikasi.getId());

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    notifikasi.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            if (alarmManager != null) {
                alarmManager.cancel(pendingIntent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return obatList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaObat, tvBentuk, tvDosis, tvJam, tvFrekuensi;
        ImageButton btnHapus;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNamaObat = itemView.findViewById(R.id.tv_nama_obat);
            tvBentuk = itemView.findViewById(R.id.tv_bentuk);
            tvDosis = itemView.findViewById(R.id.tv_dosis);
            tvJam = itemView.findViewById(R.id.tv_jam);
            tvFrekuensi = itemView.findViewById(R.id.tv_frekuensi);
            btnHapus = itemView.findViewById(R.id.btn_hapus);
        }
    }
}