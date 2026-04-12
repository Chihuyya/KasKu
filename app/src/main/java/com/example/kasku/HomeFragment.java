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
    private TextView tvSaldo, tvWelcome, btnClearDashboard, tvTotalPemasukan, tvTotalPengeluaran;
    private RecyclerView rvRecentActivity;

    private static final String URL_GET = "http://10.0.2.2/kasku/get_transaksi.php";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        tvSaldo = root.findViewById(R.id.tvSaldo);
        tvWelcome = root.findViewById(R.id.tvWelcome);
        rvRecentActivity = root.findViewById(R.id.rvRecentActivity);
        btnClearDashboard = root.findViewById(R.id.btnClearDashboard);
        tvTotalPemasukan = root.findViewById(R.id.tvTotalPemasukan);
        tvTotalPengeluaran = root.findViewById(R.id.tvTotalPengeluaran);

        Button btnPemasukan = root.findViewById(R.id.btnPemasukan);
        Button btnPengeluaran = root.findViewById(R.id.btnPengeluaran);

        if (btnPemasukan != null) {
            btnPemasukan.setOnClickListener(v -> startActivity(new Intent(getActivity(), PemasukanActivity.class)));
        }
        if (btnPengeluaran != null) {
            btnPengeluaran.setOnClickListener(v -> startActivity(new Intent(getActivity(), PengeluaranActivity.class)));
        }

        if (btnClearDashboard != null) {
            btnClearDashboard.setOnClickListener(v -> {
                if (rvRecentActivity != null) {
                    rvRecentActivity.setAdapter(null);
                    Toast.makeText(getContext(), "Dashboard dibersihkan (UI)", Toast.LENGTH_SHORT).show();
                }
            });
        }

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDashboardDariServer();
    }

    private void updateDashboardDariServer() {
        if (getContext() == null || getView() == null) return;

        SharedPreferences sharedPref = getActivity().getSharedPreferences("KasKuPrefs", Context.MODE_PRIVATE);
        String savedUser = sharedPref.getString("current_user", "Guest");

        if (tvWelcome != null) {
            tvWelcome.setText("HI " + savedUser);
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_GET,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        Locale localeID = new Locale("in", "ID");
                        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);

                        // 1. UPDATE SALDO
                        double saldo = jsonObject.getDouble("saldo");
                        if (tvSaldo != null) {
                            tvSaldo.setText(formatRupiah.format(saldo));
                        }

                        // 2. UPDATE TOTAL MASUK & KELUAR
                        double totalMasuk = jsonObject.getDouble("total_pemasukan");
                        double totalKeluar = jsonObject.getDouble("total_pengeluaran");
                        if (tvTotalPemasukan != null) tvTotalPemasukan.setText(formatRupiah.format(totalMasuk));
                        if (tvTotalPengeluaran != null) tvTotalPengeluaran.setText(formatRupiah.format(totalKeluar));

                        // 3. UPDATE LIST RECENT ACTIVITY
                        JSONArray jsonArray = jsonObject.getJSONArray("riwayat");
                        ArrayList<TransaksiModel> dataList = new ArrayList<>();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            String rawTipe = obj.getString("tipe");
                            String tipe = rawTipe.substring(0, 1).toUpperCase() + rawTipe.substring(1);
                            double jumlah = obj.getDouble("jumlah");
                            String keterangan = obj.getString("keterangan");
                            String tanggal = obj.getString("tanggal");

                            dataList.add(new TransaksiModel(tipe, jumlah, keterangan, tanggal));
                        }

                        if (rvRecentActivity != null) {
                            TransaksiAdapter adapter = new TransaksiAdapter(dataList);
                            rvRecentActivity.setLayoutManager(new LinearLayoutManager(getContext()));
                            rvRecentActivity.setAdapter(adapter);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(getContext(), "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", savedUser);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(stringRequest);
    }
}