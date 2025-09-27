package com.example.eticketapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText etUsername, etPassword;
    Button btnLogin, btnGoRegister;
    DatabaseHelper dbHelper;
    CardView loginCard;
    View headerLayout;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("login_prefs", MODE_PRIVATE);

        initializeViews();
        setupAnimations();
        setupClickListeners();

        // Cek jika sudah login, langsung ke MainActivity
        checkIfAlreadyLoggedIn();
    }

    private void initializeViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        loginCard = findViewById(R.id.loginCard);
        headerLayout = findViewById(R.id.headerLayout);
    }

    private void setupAnimations() {
        // Animasi untuk header
        Animation headerAnim = AnimationUtils.loadAnimation(this, R.anim.slide_down);
        headerLayout.startAnimation(headerAnim);

        // Animasi untuk card login
        Animation cardAnim = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        loginCard.startAnimation(cardAnim);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> {
            // Animasi tombol login
            Animation bounceAnim = AnimationUtils.loadAnimation(LoginActivity.this, R.anim.bounce);
            btnLogin.startAnimation(bounceAnim);

            // Delay sedikit untuk animasi
            btnLogin.postDelayed(this::loginUser, 100);
        });

        btnGoRegister.setOnClickListener(v -> {
            // Animasi tombol register
            Animation bounceAnim = AnimationUtils.loadAnimation(LoginActivity.this, R.anim.bounce);
            btnGoRegister.startAnimation(bounceAnim);

            btnGoRegister.postDelayed(() -> {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }, 100);
        });
    }

    private void checkIfAlreadyLoggedIn() {
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        if (isLoggedIn) {
            // Auto redirect ke MainActivity jika sudah login
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void loginUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showShakeAnimation();
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isValid = dbHelper.loginUser(username, password);
        if (isValid) {
            // SIMPAN STATUS LOGIN
            saveLoginState(username);

            Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        } else {
            showShakeAnimation();
            Toast.makeText(this, "Username atau password salah", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveLoginState(String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("username", username);
        editor.putLong("loginTime", System.currentTimeMillis());
        editor.apply();
    }

    private void showShakeAnimation() {
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        loginCard.startAnimation(shake);
    }
}