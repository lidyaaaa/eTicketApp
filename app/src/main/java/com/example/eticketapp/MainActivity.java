package com.example.eticketapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvPesawat;
    private FloatingActionButton fabAdd;
    private Toolbar toolbar;
    private DatabaseHelper dbHelper;
    private List<PesawatModel> pesawatList;
    private TextView tvWelcome;
    private RelativeLayout profileMenu;
    private ImageView ivProfile;
    private SharedPreferences sharedPreferences;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // CEK LOGIN STATE SEBELUM SET CONTENT VIEW
        sharedPreferences = getSharedPreferences("login_prefs", MODE_PRIVATE);
        if (!isUserLoggedIn()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        loadData();

        // Ambil username dari SharedPreferences untuk profile
        currentUsername = sharedPreferences.getString("username", "User");
    }

    private void initializeViews() {
        dbHelper = new DatabaseHelper(this);
        rvPesawat = findViewById(R.id.rvPesawat);
        fabAdd = findViewById(R.id.fabAdd);
        toolbar = findViewById(R.id.toolbar);
        tvWelcome = findViewById(R.id.tvWelcome);
        profileMenu = findViewById(R.id.profileMenu);
        ivProfile = findViewById(R.id.ivProfile);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupRecyclerView() {
        rvPesawat.setLayoutManager(new LinearLayoutManager(this));
        rvPesawat.setHasFixedSize(true);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddPesawatActivity.class);
            startActivity(intent);
        });

        // Profile menu click listener
        profileMenu.setOnClickListener(v -> showProfileMenu());

        // Long press on profile for quick logout
        profileMenu.setOnLongClickListener(v -> {
            showLogoutDialog();
            return true;
        });
    }

    private boolean isUserLoggedIn() {
        return sharedPreferences.getBoolean("isLoggedIn", false);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void showProfileMenu() {
        PopupMenu popupMenu = new PopupMenu(this, profileMenu, Gravity.END);
        popupMenu.getMenuInflater().inflate(R.menu.profile_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_profile) {
                showProfileDialog();
                return true;
            } else if (id == R.id.menu_settings) {
                Toast.makeText(this, "Pengaturan akan datang soon!", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.menu_logout) {
                showLogoutDialog();
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void showProfileDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_profile, null);

        TextView tvUsername = dialogView.findViewById(R.id.tvUsername);
        TextView tvEmail = dialogView.findViewById(R.id.tvEmail);
        Button btnClose = dialogView.findViewById(R.id.btnClose);

        // Gunakan username dari SharedPreferences
        tvUsername.setText(currentUsername);
        tvEmail.setText(currentUsername + "@eticket.com"); // Email dummy

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin logout dari akun " + currentUsername + "?")
                .setPositiveButton("Ya", (dialog, which) -> logout())
                .setNegativeButton("Tidak", null)
                .show();
    }

    private void logout() {
        // Clear SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Navigate to LoginActivity
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();

        Toast.makeText(this, "Logout berhasil", Toast.LENGTH_SHORT).show();
    }

    private void loadData() {
        pesawatList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllPesawat();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                pesawatList.add(new PesawatModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID_PESAWAT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MASKAPAI)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ASAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TUJUAN)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TGL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JAM)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_HARGA))
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }

        // Update welcome text based on data availability
        if (pesawatList.isEmpty()) {
            tvWelcome.setText("Tidak ada penerbangan tersedia. Tambahkan penerbangan pertama!");
        } else {
            tvWelcome.setText("Pesan tiket penerbangan dengan mudah");
        }

        PesawatAdapter adapter = new PesawatAdapter(pesawatList, new OnItemClickListener() {
            @Override
            public void onViewClick(int position) {
                showFlightDetails(position);
            }

            @Override
            public void onEditClick(int position) {
                editFlight(position);
            }

            @Override
            public void onDeleteClick(int position) {
                deleteFlight(position);
            }

            @Override
            public void onBookClick(int position) {
                bookFlight(position);
            }
        });

        rvPesawat.setAdapter(adapter);
    }

    private void showFlightDetails(int position) {
        PesawatModel p = pesawatList.get(position);
        String message = String.format(
                "✈️ %s\n\n🛫 %s → 🛬 %s\n\n📅 %s\n⏰ %s\n\n💰 Rp %,d",
                p.getMaskapai(), p.getAsal(), p.getTujuan(),
                p.getTanggal(), p.getJam(), p.getHarga()
        );

        new AlertDialog.Builder(this)
                .setTitle("Detail Penerbangan")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void editFlight(int position) {
        PesawatModel p = pesawatList.get(position);
        Intent intent = new Intent(MainActivity.this, AddPesawatActivity.class);
        intent.putExtra("edit_id", p.getId());
        startActivity(intent);
    }

    private void deleteFlight(int position) {
        PesawatModel p = pesawatList.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Hapus Penerbangan")
                .setMessage("Yakin ingin menghapus penerbangan " + p.getMaskapai() + "?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    boolean deleted = dbHelper.deletePesawat(p.getId());
                    if (deleted) {
                        Toast.makeText(MainActivity.this, "Penerbangan berhasil dihapus", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(MainActivity.this, "Gagal menghapus penerbangan", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void bookFlight(int position) {
        PesawatModel p = pesawatList.get(position);
        String ticketInfo = String.format("%s\n%s - %s\n%s %s",
                p.getMaskapai(), p.getAsal(), p.getTujuan(), p.getTanggal(), p.getJam());

        Intent intent = new Intent(MainActivity.this, PaymentActivity.class);
        intent.putExtra("ticket_info", ticketInfo);
        intent.putExtra("price", p.getHarga());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}