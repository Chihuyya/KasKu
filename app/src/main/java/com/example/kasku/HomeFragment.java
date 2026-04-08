package com.example.kasku.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kasku.DatabaseHelper;
import com.example.kasku.PemasukanActivity;
import com.example.kasku.PengeluaranActivity;
import com.example.kasku.R;
import com.example.kasku.TransaksiAdapter;
import com.example.kasku.TransaksiModel;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvSaldo;
    private RecyclerView rvRecentActivity;
    private DatabaseHelper db;
    private LinearLayout btnPemasukan, btnPengeluaran;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        // 1. Inisialisasi View
        tvSaldo = root.findViewById(R.id.tvSaldo);
        rvRecentActivity = root.findViewById(R.id.rvRecentActivity);
        db = new DatabaseHelper(getContext());

        // 2. Inisialisasi Tombol (Pastikan ID ini sesuai dengan yang ada di XML-mu)
        btnPemasukan = root.findViewById(R.id.btnPemasukan);
        btnPengeluaran = root.findViewById(R.id.btnPengeluaran);

        // 3. Logika Klik Tombol Pemasukan
        if (btnPemasukan != null) {
            btnPemasukan.setOnClickListener(v -> {
                // Memanggil PemasukanActivity
                Intent intent = new Intent(getActivity(), PemasukanActivity.class);
                startActivity(intent);
            });
        }

        // 4. Logika Klik Tombol Pengeluaran
        if (btnPengeluaran != null) {
            btnPengeluaran.setOnClickListener(v -> {
                // Memanggil PengeluaranActivity
                Intent intent = new Intent(getActivity(), PengeluaranActivity.class);
                startActivity(intent);
            });
        }

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboard();
    }

    private void updateDashboard() {
        // Update Saldo
        double totalSaldo = db.getTotalSaldo();
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);

        if (tvSaldo != null) {
            tvSaldo.setText(formatRupiah.format(totalSaldo));
        }

        // Update List Transaksi
        ArrayList<TransaksiModel> dataList = db.getAllTransaksi();
        TransaksiAdapter adapter = new TransaksiAdapter(dataList);

        if (rvRecentActivity != null) {
            rvRecentActivity.setLayoutManager(new LinearLayoutManager(getContext()));
            rvRecentActivity.setAdapter(adapter);
        }
    }
}