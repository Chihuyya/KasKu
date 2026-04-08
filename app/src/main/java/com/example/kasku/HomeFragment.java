package com.example.kasku;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
    private TextView tvSaldo;
    private RecyclerView rvRecentActivity;
    private DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        tvSaldo = root.findViewById(R.id.tvSaldo);
        rvRecentActivity = root.findViewById(R.id.rvRecentActivity);

        LinearLayout btnPemasukan = root.findViewById(R.id.btnPemasukan);
        LinearLayout btnPengeluaran = root.findViewById(R.id.btnPengeluaran);

        if (btnPemasukan != null) btnPemasukan.setOnClickListener(v -> startActivity(new Intent(getActivity(), PemasukanActivity.class)));
        if (btnPengeluaran != null) btnPengeluaran.setOnClickListener(v -> startActivity(new Intent(getActivity(), PengeluaranActivity.class)));

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            db = new DatabaseHelper(getContext());
            updateDashboard();
        }
    }

    private void updateDashboard() {
        double totalSaldo = db.getTotalSaldo();
        tvSaldo.setText(NumberFormat.getCurrencyInstance(new Locale("in", "ID")).format(totalSaldo));

        ArrayList<TransaksiModel> dataList = db.getAllTransaksi();
        TransaksiAdapter adapter = new TransaksiAdapter(dataList);
        rvRecentActivity.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRecentActivity.setAdapter(adapter);
    }
}