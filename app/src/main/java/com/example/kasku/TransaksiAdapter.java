package com.example.kasku;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {
    private ArrayList<TransaksiModel> list;

    public TransaksiAdapter(ArrayList<TransaksiModel> list) { this.list = list; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Gunakan layout item_transaksi (kita buat di langkah bawah)
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransaksiModel data = list.get(position);
        holder.tvKeterangan.setText(data.getKeterangan());
        holder.tvTipe.setText(data.getTipe());

        if (data.getTipe().equals("Pemasukan")) {
            holder.tvJumlah.setText("+Rp " + data.getJumlah());
            holder.tvJumlah.setTextColor(android.graphics.Color.GREEN);
        } else {
            holder.tvJumlah.setText("-Rp " + data.getJumlah());
            holder.tvJumlah.setTextColor(android.graphics.Color.RED);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKeterangan, tvTipe, tvJumlah;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKeterangan = itemView.findViewById(R.id.itemKeterangan);
            tvTipe = itemView.findViewById(R.id.itemTipe);
            tvJumlah = itemView.findViewById(R.id.itemJumlah);
        }
    }
}