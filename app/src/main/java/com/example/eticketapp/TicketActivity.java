package com.example.eticketapp;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.text.NumberFormat;
import java.util.Locale;

public class TicketActivity extends AppCompatActivity {

    TextView tvBooking, tvTicketInfo, tvPrice;
    ImageView ivQR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        // Setup action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("E-Ticket");
        }

        initializeViews();
        loadTicketData();
        generateQRCode();
    }

    private void initializeViews() {
        tvBooking = findViewById(R.id.tvBooking);
        tvTicketInfo = findViewById(R.id.tvTicketInfo);
        tvPrice = findViewById(R.id.tvPrice);
        ivQR = findViewById(R.id.ivQR);
    }

    private void loadTicketData() {
        String bookingNo = getIntent().getStringExtra("booking_no");
        String ticketInfo = getIntent().getStringExtra("ticket_info");
        int price = getIntent().getIntExtra("price", 0);

        if (bookingNo == null || ticketInfo == null) {
            Toast.makeText(this, "Data tiket tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvBooking.setText(bookingNo);
        tvTicketInfo.setText(ticketInfo);

        // Format price with thousand separators
        String formattedPrice = "Rp " + NumberFormat.getNumberInstance(Locale.US).format(price);
        tvPrice.setText(formattedPrice);
    }

    private void generateQRCode() {
        String bookingNo = getIntent().getStringExtra("booking_no");

        if (bookingNo != null) {
            try {
                BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                Bitmap bitmap = barcodeEncoder.encodeBitmap(
                        bookingNo,
                        BarcodeFormat.QR_CODE,
                        400,
                        400
                );
                ivQR.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal generate QR code", Toast.LENGTH_SHORT).show();

                // Fallback: Set default icon if QR generation fails
                ivQR.setImageResource(R.drawable.ic_ticket);
                ivQR.setColorFilter(getResources().getColor(R.color.blue_primary));
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}