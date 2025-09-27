package com.example.eticketapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.textfield.TextInputEditText;

public class AddPesawatActivity extends AppCompatActivity {

    TextInputEditText etMaskapai, etAsal, etTujuan, etTanggal, etJam, etHarga;
    Button btnSave, btnBack;
    DatabaseHelper dbHelper;
    int editId = -1;
    CardView formCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pesawat);

        // Setup action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(editId == -1 ? "Tambah Penerbangan" : "Edit Penerbangan");
        }

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        setupAnimations();
        setupClickListeners();

        // Cek edit mode
        if (getIntent().hasExtra("edit_id")) {
            editId = getIntent().getIntExtra("edit_id", -1);
            if (editId != -1) {
                loadData(editId);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Edit Penerbangan");
                }
            }
        }
    }

    private void initializeViews() {
        etMaskapai = findViewById(R.id.etMaskapai);
        etAsal = findViewById(R.id.etAsal);
        etTujuan = findViewById(R.id.etTujuan);
        etTanggal = findViewById(R.id.etTanggal);
        etJam = findViewById(R.id.etJam);
        etHarga = findViewById(R.id.etHarga);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        formCard = findViewById(R.id.formCard); // Pastikan ID ini ada di XML
    }

    private void setupAnimations() {
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        formCard.startAnimation(slideUp);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            btnSave.startAnimation(bounce);
            btnSave.postDelayed(this::saveData, 100);
        });

        btnBack.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            btnBack.startAnimation(bounce);
            btnBack.postDelayed(this::finish, 100);
        });
    }

    private void loadData(int id) {
        Cursor cursor = dbHelper.getAllPesawat();
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int currentId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID_PESAWAT));
                    if (currentId == id) {
                        etMaskapai.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MASKAPAI)));
                        etAsal.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ASAL)));
                        etTujuan.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TUJUAN)));
                        etTanggal.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TGL)));
                        etJam.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JAM)));
                        etHarga.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_HARGA))));
                        break;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
    }

    private void saveData() {
        String maskapai = etMaskapai.getText().toString().trim();
        String asal = etAsal.getText().toString().trim();
        String tujuan = etTujuan.getText().toString().trim();
        String tanggal = etTanggal.getText().toString().trim();
        String jam = etJam.getText().toString().trim();
        String hargaStr = etHarga.getText().toString().trim();

        if (maskapai.isEmpty() || asal.isEmpty() || tujuan.isEmpty() ||
                tanggal.isEmpty() || jam.isEmpty() || hargaStr.isEmpty()) {
            showShakeAnimation();
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        int harga;
        try {
            harga = Integer.parseInt(hargaStr);
        } catch (NumberFormatException e) {
            showShakeAnimation();
            etHarga.setError("Harga harus berupa angka");
            return;
        }

        boolean result;
        if (editId == -1) {
            result = dbHelper.insertPesawat(maskapai, asal, tujuan, tanggal, jam, harga);
        } else {
            result = dbHelper.updatePesawat(editId, maskapai, asal, tujuan, tanggal, jam, harga);
        }

        if (result) {
            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            showShakeAnimation();
            Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
        }
    }

    private void showShakeAnimation() {
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        formCard.startAnimation(shake);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}