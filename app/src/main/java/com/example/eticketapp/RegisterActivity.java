package com.example.eticketapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    TextInputEditText etUsername, etEmail, etPassword;
    Button btnRegister, btnGoLogin;
    DatabaseHelper dbHelper;
    CardView registerCard;
    android.view.View headerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        setupAnimations();
        setupClickListeners();
    }

    private void initializeViews() {
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoLogin = findViewById(R.id.btnGoLogin);
        registerCard = findViewById(R.id.registerCard);
        headerLayout = findViewById(R.id.headerLayout);
    }

    private void setupAnimations() {
        // Animasi untuk header
        Animation headerAnim = AnimationUtils.loadAnimation(this, R.anim.slide_down);
        headerLayout.startAnimation(headerAnim);

        // Animasi untuk card register
        Animation cardAnim = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        registerCard.startAnimation(cardAnim);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> {
            // Animasi tombol register
            Animation bounceAnim = AnimationUtils.loadAnimation(RegisterActivity.this, R.anim.bounce);
            btnRegister.startAnimation(bounceAnim);

            // Delay sedikit untuk animasi
            btnRegister.postDelayed(this::registerUser, 100);
        });

        btnGoLogin.setOnClickListener(v -> {
            // Animasi tombol login
            Animation bounceAnim = AnimationUtils.loadAnimation(RegisterActivity.this, R.anim.bounce);
            btnGoLogin.startAnimation(bounceAnim);

            btnGoLogin.postDelayed(() -> {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
            }, 100);
        });
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showShakeAnimation();
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validasi email format
        if (!isValidEmail(email)) {
            showShakeAnimation();
            etEmail.setError("Format email tidak valid");
            return;
        }

        if (dbHelper.isUsernameExists(username)) {
            showShakeAnimation();
            etUsername.setError("Username sudah terdaftar");
            return;
        }

        boolean success = dbHelper.registerUser(username, email, password);
        if (success) {
            Toast.makeText(this, "Registrasi berhasil!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        } else {
            showShakeAnimation();
            Toast.makeText(this, "Gagal registrasi", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return email.matches(emailPattern);
    }

    private void showShakeAnimation() {
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        registerCard.startAnimation(shake);
    }
}