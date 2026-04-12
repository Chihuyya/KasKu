package com.example.kasku;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Import Volley & JSON
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;

    // URL PHP untuk mengambil data (Sama persis kayak di Home)
    private static final String URL_GET = "http://10.0.2.2/kasku/get_transaksi.php";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Hubungkan ke layout XML (Pastikan nama file XML-nya benar fragment_history)
        View root = inflater.inflate(R.layout.fragment_history, container, false);

        // ⚠️ PENTING: Sesuaikan ID ini dengan ID RecyclerView di fragment_history.xml kamu!
        // Kalau di XML kamu namanya bukan rvHistory, ganti ya.
        rvHistory = root.findViewById(R.id.rvHistory);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Ambil data tiap kali tab Activity dibuka
        loadHistoryDariServer();
    }

    private void loadHistoryDariServer() {
        if (getContext() == null || getView() == null) return;

        // Ambil data username yang lagi login
        SharedPreferences sharedPref = getActivity().getSharedPreferences("KasKuPrefs", Context.MODE_PRIVATE);
        String savedUser = sharedPref.getString("current_user", "Guest");

        // Request ke server pakai Volley
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_GET,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray jsonArray = jsonObject.getJSONArray("riwayat");
                        ArrayList<TransaksiModel> dataList = new ArrayList<>();

                        // Loop data dari JSON
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            String rawTipe = obj.getString("tipe");
                            String tipe = rawTipe.substring(0, 1).toUpperCase() + rawTipe.substring(1);
                            double jumlah = obj.getDouble("jumlah");
                            String keterangan = obj.getString("keterangan");
                            String tanggal = obj.getString("tanggal");

                            // Masukkan ke model (Sama dengan yang di Home)
                            dataList.add(new TransaksiModel(tipe, jumlah, keterangan, tanggal));
                        }

                        // Tampilkan ke layar
                        if (rvHistory != null) {
                            TransaksiAdapter adapter = new TransaksiAdapter(dataList);
                            rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
                            rvHistory.setAdapter(adapter);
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
                params.put("username", savedUser); // Kirim username ke PHP
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(stringRequest);
    }
}