package com.example.kasku;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private DatabaseHelper db;
    private TransaksiAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Menyambungkan dengan file XML fragment_history
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        // Inisialisasi RecyclerView
        rvHistory = view.findViewById(R.id.rvHistory);
        db = new DatabaseHelper(getContext());

        return view;
    }

    // Kita gunakan onResume agar setiap kali user pindah tab ke Activity,
    // datanya selalu paling baru (di-refresh)
    @Override
    public void onResume() {
        super.onResume();

        // 1. Ambil data dari database
        ArrayList<TransaksiModel> dataList = db.getAllTransaksi();

        // 2. Pasang data ke Adapter
        adapter = new TransaksiAdapter(dataList);

        // 3. Tampilkan ke layar
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHistory.setAdapter(adapter);
    }
}