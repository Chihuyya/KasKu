package com.example.kasku;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.TransaksiViewHolder> {

    private ArrayList<TransaksiModel> dataList;

    public TransaksiAdapter(ArrayList<TransaksiModel> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public TransaksiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Sambungkan ke desain CardView yang baru
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaksi, parent, false);
        return new TransaksiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransaksiViewHolder holder, int position) {
        TransaksiModel model = dataList.get(position);

        holder.tvTipe.setText(model.getTipe());
        holder.tvKeterangan.setText(model.getKeterangan());
        holder.tvTanggal.setText(model.getTanggal());

        // Format angka jadi Rupiah (Rp)
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        String nominal = formatRupiah.format(model.getJumlah());

        // Logika pewarnaan otomatis (Hijau untuk Pemasukan, Merah untuk Pengeluaran)
        if (model.getTipe().equalsIgnoreCase("Pemasukan")) {
            holder.tvJumlah.setText("+" + nominal);
            holder.tvJumlah.setTextColor(Color.parseColor("#4CAF50")); // Hijau
            holder.tvTipe.setTextColor(Color.parseColor("#26C6DA")); // Biru muda
        } else {
            holder.tvJumlah.setText("-" + nominal);
            holder.tvJumlah.setTextColor(Color.parseColor("#F44336")); // Merah
            holder.tvTipe.setTextColor(Color.parseColor("#FF9800")); // Orange
        }
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class TransaksiViewHolder extends RecyclerView.ViewHolder {
        TextView tvTipe, tvKeterangan, tvJumlah, tvTanggal;

        public TransaksiViewHolder(@NonNull View itemView) {
            super(itemView);
            // ID ini sudah disamakan dengan file item_transaksi.xml yang baru
            tvTipe = itemView.findViewById(R.id.tvTipe);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
        }
    }
}