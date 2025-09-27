package com.example.eticketapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.NumberFormat;
import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    TextView tvTicketInfo, tvPrice;
    Button btnPay;
    CardView cardCreditCard, cardBankTransfer, cardDigitalWallet;
    ImageView ivCreditCardCheck, ivBankCheck, ivWalletCheck;
    DatabaseHelper dbHelper;

    private String selectedPaymentMethod = "Kartu Kredit/Debit"; // Default selection

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Setup action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Pembayaran");
        }

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        setupPaymentMethodSelection();
        setupAnimations();
        setupClickListeners();
        loadTicketData();
    }

    private void initializeViews() {
        tvTicketInfo = findViewById(R.id.tvTicketInfo);
        tvPrice = findViewById(R.id.tvPrice);
        btnPay = findViewById(R.id.btnPay);

        // Payment method cards
        cardCreditCard = findViewById(R.id.cardCreditCard);
        cardBankTransfer = findViewById(R.id.cardBankTransfer);
        cardDigitalWallet = findViewById(R.id.cardDigitalWallet);

        // Check icons
        ivCreditCardCheck = findViewById(R.id.ivCreditCardCheck);
        ivBankCheck = findViewById(R.id.ivBankCheck);
        ivWalletCheck = findViewById(R.id.ivWalletCheck);
    }

    private void setupPaymentMethodSelection() {
        // Set initial selection (Credit Card)
        updatePaymentMethodSelection("Kartu Kredit/Debit");

        // Credit Card selection
        cardCreditCard.setOnClickListener(v -> {
            updatePaymentMethodSelection("Kartu Kredit/Debit");
            animateSelection(cardCreditCard);
        });

        // Bank Transfer selection
        cardBankTransfer.setOnClickListener(v -> {
            updatePaymentMethodSelection("Transfer Bank");
            animateSelection(cardBankTransfer);
        });

        // Digital Wallet selection
        cardDigitalWallet.setOnClickListener(v -> {
            updatePaymentMethodSelection("Dompet Digital");
            animateSelection(cardDigitalWallet);
        });
    }

    private void updatePaymentMethodSelection(String method) {
        selectedPaymentMethod = method;

        // Reset all check icons to gray
        ivCreditCardCheck.setImageTintList(getColorStateList(R.color.light_gray));
        ivBankCheck.setImageTintList(getColorStateList(R.color.light_gray));
        ivWalletCheck.setImageTintList(getColorStateList(R.color.light_gray));

        // Set selected method to blue
        switch (method) {
            case "Kartu Kredit/Debit":
                ivCreditCardCheck.setImageTintList(getColorStateList(R.color.blue_primary));
                break;
            case "Transfer Bank":
                ivBankCheck.setImageTintList(getColorStateList(R.color.blue_primary));
                break;
            case "Dompet Digital":
                ivWalletCheck.setImageTintList(getColorStateList(R.color.blue_primary));
                break;
        }
    }

    private void animateSelection(CardView cardView) {
        Animation scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.bounce);
        cardView.startAnimation(scaleAnimation);
    }

    private void setupAnimations() {
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        btnPay.startAnimation(slideUp);
    }

    private void setupClickListeners() {
        btnPay.setOnClickListener(v -> {
            // Animation effect
            Animation bounce = AnimationUtils.loadAnimation(PaymentActivity.this, R.anim.bounce);
            btnPay.startAnimation(bounce);

            // Delay for animation
            btnPay.postDelayed(this::processPayment, 150);
        });
    }

    private void loadTicketData() {
        Intent intent = getIntent();
        String ticketInfo = intent.getStringExtra("ticket_info");
        int price = intent.getIntExtra("price", 0);

        if (ticketInfo != null) {
            tvTicketInfo.setText(ticketInfo);
        }

        // Format price with thousand separators
        String formattedPrice = "Rp " + NumberFormat.getNumberInstance(Locale.US).format(price);
        tvPrice.setText(formattedPrice);
    }

    private void processPayment() {
        Intent intent = getIntent();
        String ticketInfo = intent.getStringExtra("ticket_info");
        int price = intent.getIntExtra("price", 0);

        if (ticketInfo == null || price == 0) {
            Toast.makeText(this, "Data tiket tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show payment confirmation dialog
        showPaymentConfirmation(ticketInfo, price);
    }

    private void showPaymentConfirmation(String ticketInfo, int price) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Konfirmasi Pembayaran")
                .setMessage("Metode: " + selectedPaymentMethod +
                        "\nTotal: Rp " + NumberFormat.getNumberInstance(Locale.US).format(price) +
                        "\n\nLanjutkan pembayaran?")
                .setPositiveButton("Ya, Bayar", (dialog, which) -> {
                    completePayment(ticketInfo, price);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void completePayment(String ticketInfo, int price) {
        // Generate booking number
        String bookingNo = "ETK" + System.currentTimeMillis();

        // Save to database
        long bookingId = dbHelper.insertBooking(bookingNo, ticketInfo + "\nMetode: " + selectedPaymentMethod, price);

        if (bookingId != -1) {
            Toast.makeText(this, "Pembayaran dengan " + selectedPaymentMethod + " berhasil!", Toast.LENGTH_SHORT).show();

            // Navigate to ticket activity
            Intent ticketIntent = new Intent(PaymentActivity.this, TicketActivity.class);
            ticketIntent.putExtra("booking_no", bookingNo);
            ticketIntent.putExtra("ticket_info", ticketInfo + "\nMetode Pembayaran: " + selectedPaymentMethod);
            ticketIntent.putExtra("price", price);
            startActivity(ticketIntent);
            finish();
        } else {
            Toast.makeText(this, "Gagal memproses pembayaran", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}