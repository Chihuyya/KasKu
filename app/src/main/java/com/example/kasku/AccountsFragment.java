package com.example.kasku;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AccountsFragment extends Fragment {

    RecyclerView rvHistoryLogin;
    DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_accounts, container, false);

        db = new DatabaseHelper(requireContext());
        rvHistoryLogin = view.findViewById(R.id.rvHistoryLogin);

        // Ambil data mentah (string ArrayList) dari database kamu yang sudah ada
        ArrayList<String> rawHistoryList = db.getLoginHistory();

        // Ubah stringArrayList mentah menjadi daftar objek model yang lebih bersih
        ArrayList<LoginRecord> historyRecords = parseRawHistory(rawHistoryList);

        // Set up RecyclerView
        LoginHistoryAdapter adapter = new LoginHistoryAdapter(historyRecords);
        rvHistoryLogin.setAdapter(adapter);

        return view;
    }

    // --- FUNGSI PARSING DATA MENTAH (Gunakan data kamu yang sudah ada) ---
    private ArrayList<LoginRecord> parseRawHistory(ArrayList<String> rawList) {
        ArrayList<LoginRecord> records = new ArrayList<>();
        // String asli formatnya adalah: "User: Khaisqn\nEmail: khaisqnn@gmail.com\nWaktu: 12-04-2026 16:59:12"
        for (String raw : rawList) {
            String[] lines = raw.split("\n");
            String username = lines[0].split(": ")[1];
            String email = lines[1].split(": ")[1];
            String time = lines[2].split(": ")[1];
            records.add(new LoginRecord(username, email, time));
        }
        return records;
    }

    // --- INNER CLASS: MODEL OBJEK MODEL ---
    private static class LoginRecord {
        String username;
        String email;
        String time;

        public LoginRecord(String username, String email, String time) {
            this.username = username;
            this.email = email;
            this.time = time;
        }
    }

    // --- INNER CLASS: ADAPTER RECYCLERVIEW ---
    private class LoginHistoryAdapter extends RecyclerView.Adapter<LoginHistoryViewHolder> {
        private final ArrayList<LoginRecord> records;

        public LoginHistoryAdapter(ArrayList<LoginRecord> records) {
            this.records = records;
        }

        @NonNull
        @Override
        public LoginHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_login_history, parent, false);
            return new LoginHistoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull LoginHistoryViewHolder holder, int position) {
            LoginRecord record = records.get(position);
            holder.bind(record);
        }

        @Override
        public int getItemCount() {
            return records.size();
        }
    }

    // --- INNER CLASS: VIEWHOLDER RECYCLERVIEW ---
    private class LoginHistoryViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatar;
        TextView tvUsername, tvEmail, tvTime;

        public LoginHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.imgUserAvatar);
            tvUsername = itemView.findViewById(R.id.tvHistoryUsername);
            tvEmail = itemView.findViewById(R.id.tvHistoryEmail);
            tvTime = itemView.findViewById(R.id.tvHistoryTime);
        }

        public void bind(LoginRecord record) {
            tvUsername.setText(record.username);
            tvEmail.setText(record.email);
            // Format waktu database mentah kamu jadi lebih wah (enak dibaca)
            tvTime.setText(formatTime(record.time));
        }

        // Fungsi utilitas untuk mengubah format waktu
        private String formatTime(String rawTime) {
            // Ubah format database mentah '12-04-2026 16:59:12'
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
            // Jadi format yang lebih wah '12 Apr 2026, 16:59'
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            try {
                Date date = inputFormat.parse(rawTime);
                if (date != null) {
                    return outputFormat.format(date);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
            // Jika parsing gagal, kembalikan waktu mentah database
            return rawTime;
        }
    }
}