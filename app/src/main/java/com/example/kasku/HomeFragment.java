package com.example.kasku;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class HomeFragment extends Fragment {
    private TextView tvSaldo, tvWelcome;
    private RecyclerView rvRecentActivity;
    private DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        tvSaldo = root.findViewById(R.id.tvSaldo);
        tvWelcome = root.findViewById(R.id.tvWelcome);
        rvRecentActivity = root.findViewById(R.id.rvRecentActivity);

        Button btnPemasukan = root.findViewById(R.id.btnPemasukan);
        Button btnPengeluaran = root.findViewById(R.id.btnPengeluaran);

        if (btnPemasukan != null) btnPemasukan.setOnClickListener(v -> startActivity(new Intent(getActivity(), PemasukanActivity.class)));
        if (btnPengeluaran != null) btnPengeluaran.setOnClickListener(v -> startActivity(new Intent(getActivity(), PengeluaranActivity.class)));

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboard();
    }

    private void updateDashboard() {
        if (getContext() == null || getView() == null) return;

        db = new DatabaseHelper(getContext());

        // Update Greeting Nama
        SharedPreferences sharedPref = getActivity().getSharedPreferences("KasKuPrefs", Context.MODE_PRIVATE);
        String savedUser = sharedPref.getString("current_user", "Guest");
        if (tvWelcome != null) {
            tvWelcome.setText("HI " + savedUser);
        }

        // Update Saldo
        double saldo = db.getTotalSaldo();
        if (tvSaldo != null) {
            tvSaldo.setText(NumberFormat.getCurrencyInstance(new Locale("in", "ID")).format(saldo));
        }

        // Update List
        ArrayList<TransaksiModel> dataList = db.getRecentTransaksi();
        if (rvRecentActivity != null) {
            rvRecentActivity.setLayoutManager(new LinearLayoutManager(getContext()));
            rvRecentActivity.setAdapter(new TransaksiAdapter(dataList));
        }
    }
}
