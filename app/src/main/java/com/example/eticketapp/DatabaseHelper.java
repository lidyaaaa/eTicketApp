package com.example.eticketapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "eticket.db";
    private static final int DB_VERSION = 3;

    // ================== Tabel Pesawat ==================
    public static final String TABLE_PESAWAT = "pesawat";
    public static final String COL_ID_PESAWAT = "id";
    public static final String COL_MASKAPAI = "maskapai";
    public static final String COL_ASAL = "asal";
    public static final String COL_TUJUAN = "tujuan";
    public static final String COL_TGL = "tanggal";
    public static final String COL_JAM = "jam";
    public static final String COL_HARGA = "harga";

    // ================== Tabel Users ==================
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "username";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";

    // ================== Tabel Bookings ==================
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String COL_BOOKING_ID = "id";
    public static final String COL_BOOKING_NO = "booking_no";
    public static final String COL_BOOKING_TICKETINFO = "ticket_info";
    public static final String COL_BOOKING_PRICE = "price";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users
        db.execSQL("CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USER_NAME + " TEXT,"
                + COL_USER_EMAIL + " TEXT,"
                + COL_USER_PASSWORD + " TEXT)");

        // Pesawat
        db.execSQL("CREATE TABLE " + TABLE_PESAWAT + "("
                + COL_ID_PESAWAT + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_MASKAPAI + " TEXT,"
                + COL_ASAL + " TEXT,"
                + COL_TUJUAN + " TEXT,"
                + COL_TGL + " TEXT,"
                + COL_JAM + " TEXT,"
                + COL_HARGA + " INTEGER)");

        // Bookings
        db.execSQL("CREATE TABLE " + TABLE_BOOKINGS + "("
                + COL_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_BOOKING_NO + " TEXT,"
                + COL_BOOKING_TICKETINFO + " TEXT,"
                + COL_BOOKING_PRICE + " INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PESAWAT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ================== CRUD Pesawat ==================
    public boolean insertPesawat(String maskapai, String asal, String tujuan, String tgl, String jam, int harga) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MASKAPAI, maskapai);
        cv.put(COL_ASAL, asal);
        cv.put(COL_TUJUAN, tujuan);
        cv.put(COL_TGL, tgl);
        cv.put(COL_JAM, jam);
        cv.put(COL_HARGA, harga);
        return db.insert(TABLE_PESAWAT, null, cv) != -1;
    }

    public Cursor getAllPesawat() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_PESAWAT, null);
    }

    public boolean updatePesawat(int id, String maskapai, String asal, String tujuan, String tgl, String jam, int harga) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MASKAPAI, maskapai);
        cv.put(COL_ASAL, asal);
        cv.put(COL_TUJUAN, tujuan);
        cv.put(COL_TGL, tgl);
        cv.put(COL_JAM, jam);
        cv.put(COL_HARGA, harga);
        return db.update(TABLE_PESAWAT, cv, COL_ID_PESAWAT + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deletePesawat(int id) {
        return this.getWritableDatabase().delete(TABLE_PESAWAT, COL_ID_PESAWAT + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    // ================== CRUD Booking ==================
    public long insertBooking(String bookingNo, String ticketInfo, int price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_BOOKING_NO, bookingNo);
        cv.put(COL_BOOKING_TICKETINFO, ticketInfo);
        cv.put(COL_BOOKING_PRICE, price);
        return db.insert(TABLE_BOOKINGS, null, cv);
    }

    // ================== CRUD Users ==================
// Registrasi
    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, username);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    // Login pakai username + password
    public boolean loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_NAME + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Cek username sudah terdaftar
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_NAME + "=?",
                new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

}
