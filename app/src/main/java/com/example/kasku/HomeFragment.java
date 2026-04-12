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
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Import untuk Volley dan JSON
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {
    private TextView tvSaldo, tvWelcome, btnClearDashboard;
    private RecyclerView rvRecentActivity;

    // URL PHP untuk mengambil data (Sesuaikan IP jika pakai HP asli)
    private static final String URL_GET = "http://10.0.2.2/kasku/get_transaksi.php";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        tvSaldo = root.findViewById(R.id.tvSaldo);
        tvWelcome = root.findViewById(R.id.tvWelcome);
        rvRecentActivity = root.findViewById(R.id.rvRecentActivity);
        btnClearDashboard = root.findViewById(R.id.btnClearDashboard);

        Button btnPemasukan = root.findViewById(R.id.btnPemasukan);
        Button btnPengeluaran = root.findViewById(R.id.btnPengeluaran);

        if (btnPemasukan != null) {
            btnPemasukan.setOnClickListener(v -> startActivity(new Intent(getActivity(), PemasukanActivity.class)));
        }
        if (btnPengeluaran != null) {
            btnPengeluaran.setOnClickListener(v -> startActivity(new Intent(getActivity(), PengeluaranActivity.class)));
        }

        // AKSI TOMBOL CLEAR DASHBOARD (Sementara membersihkan tampilan UI saja)
        if (btnClearDashboard != null) {
            btnClearDashboard.setOnClickListener(v -> {
                if (rvRecentActivity != null) {
                    rvRecentActivity.setAdapter(null); // Kosongkan list di layar
                    Toast.makeText(getContext(), "Dashboard dibersihkan (UI)", Toast.LENGTH_SHORT).show();
                }
            });
        }

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Selalu update data dari XAMPP tiap kali halaman ini aktif
        updateDashboardDariServer();
    }

    private void updateDashboardDariServer() {
        if (getContext() == null || getView() == null) return;

        SharedPreferences sharedPref = getActivity().getSharedPreferences("KasKuPrefs", Context.MODE_PRIVATE);
        String savedUser = sharedPref.getString("current_user", "Guest");

        if (tvWelcome != null) {
            tvWelcome.setText("HI " + savedUser);
        }

        // Mulai request ke PHP pakai Volley
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_GET,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        // 1. UPDATE SALDO DARI SERVER
                        double saldo = jsonObject.getDouble("saldo");
                        if (tvSaldo != null) {
                            tvSaldo.setText(NumberFormat.getCurrencyInstance(new Locale("in", "ID")).format(saldo));
                        }

                        // 2. UPDATE LIST RECENT ACTIVITY DARI SERVER
                        JSONArray jsonArray = jsonObject.getJSONArray("riwayat");
                        ArrayList<TransaksiModel> dataList = new ArrayList<>();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            // Ubah format tulisan agar rapi (misal: "pemasukan" jadi "Pemasukan")
                            String rawTipe = obj.getString("tipe");
                            String tipe = rawTipe.substring(0, 1).toUpperCase() + rawTipe.substring(1);

                            double jumlah = obj.getDouble("jumlah");
                            String keterangan = obj.getString("keterangan");
                            String tanggal = obj.getString("tanggal");

                            // MASUKKAN KE MODEL (Nah, ini udah aku perbaiki, angka 0-nya udah dihapus)
                            dataList.add(new TransaksiModel(tipe, jumlah, keterangan, tanggal));
                        }

                        // 3. TAMPILKAN KE RECYCLERVIEW
                        if (rvRecentActivity != null) {
                            TransaksiAdapter adapter = new TransaksiAdapter(dataList);
                            rvRecentActivity.setLayoutManager(new LinearLayoutManager(getContext()));
                            rvRecentActivity.setAdapter(adapter);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error parsing data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(getContext(), "Gagal terhubung ke server", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                // PHP akan meminta username ini untuk filter data
                params.put("username", savedUser);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(stringRequest);
    }
}