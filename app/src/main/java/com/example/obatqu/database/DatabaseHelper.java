package com.example.obatqu.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.obatqu.model.obat;
import com.example.obatqu.model.notifikasi;
import com.example.obatqu.model.RiwayatKonsumsi;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "ObatQu.db";
    private static final int DATABASE_VERSION = 1;

    // Tabel Obat
    private static final String TABLE_OBAT = "obat";
    private static final String COL_ID = "id";
    private static final String COL_NAMA_OBAT = "nama_obat";
    private static final String COL_BENTUK_OBAT = "bentuk_obat";
    private static final String COL_DOSIS = "dosis";
    private static final String COL_JAM_MINUM = "jam_minum";
    private static final String COL_STATUS_MAKAN = "status_makan";
    private static final String COL_FREKUENSI = "frekuensi";
    private static final String COL_PERSEDIAAN = "persediaan";
    private static final String COL_TANGGAL_MULAI = "tanggal_mulai";

    // Tabel Notifikasi
    private static final String TABLE_NOTIFIKASI = "notifikasi";
    private static final String COL_OBAT_ID = "obat_id";
    private static final String COL_JAM_NOTIFIKASI = "jam_notifikasi";
    private static final String COL_STATUS_AKTIF = "status_aktif";

    // Tabel Riwayat Konsumsi
    private static final String TABLE_RIWAYAT = "riwayat_konsumsi";
    private static final String COL_JAM_KONSUMSI = "jam_konsumsi";
    private static final String COL_SISA_KONSUMSI = "sisa_konsumsi";
    private static final String COL_TANGGAL = "tanggal";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            // Create table Obat
            String CREATE_OBAT_TABLE = "CREATE TABLE " + TABLE_OBAT + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAMA_OBAT + " TEXT NOT NULL, " +
                    COL_BENTUK_OBAT + " TEXT, " +
                    COL_DOSIS + " TEXT, " +
                    COL_JAM_MINUM + " TEXT, " +
                    COL_STATUS_MAKAN + " TEXT, " +
                    COL_FREKUENSI + " TEXT, " +
                    COL_PERSEDIAAN + " INTEGER DEFAULT 0, " +
                    COL_TANGGAL_MULAI + " TEXT)";
            db.execSQL(CREATE_OBAT_TABLE);
            Log.d(TAG, "✅ Table " + TABLE_OBAT + " created");

            // Create table Notifikasi
            String CREATE_NOTIFIKASI_TABLE = "CREATE TABLE " + TABLE_NOTIFIKASI + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_OBAT_ID + " INTEGER NOT NULL, " +
                    COL_NAMA_OBAT + " TEXT NOT NULL, " +
                    COL_JAM_NOTIFIKASI + " TEXT NOT NULL, " +
                    COL_STATUS_AKTIF + " INTEGER DEFAULT 1, " +
                    "FOREIGN KEY(" + COL_OBAT_ID + ") REFERENCES " + TABLE_OBAT + "(" + COL_ID + ") ON DELETE CASCADE)";
            db.execSQL(CREATE_NOTIFIKASI_TABLE);
            Log.d(TAG, "✅ Table " + TABLE_NOTIFIKASI + " created");

            // Create table Riwayat Konsumsi
            String CREATE_RIWAYAT_TABLE = "CREATE TABLE " + TABLE_RIWAYAT + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAMA_OBAT + " TEXT NOT NULL, " +
                    COL_JAM_KONSUMSI + " TEXT, " +
                    COL_DOSIS + " TEXT, " +
                    COL_SISA_KONSUMSI + " INTEGER DEFAULT 0, " +
                    COL_TANGGAL + " TEXT NOT NULL)";
            db.execSQL(CREATE_RIWAYAT_TABLE);
            Log.d(TAG, "✅ Table " + TABLE_RIWAYAT + " created");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error creating tables", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "⚠️ Upgrading database from version " + oldVersion + " to " + newVersion);

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIWAYAT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFIKASI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBAT);

        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            // Enable foreign key constraints
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    // ========================================
    // OBAT OPERATIONS
    // ========================================

    public long addObat(obat obat) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_NAMA_OBAT, obat.getNamaObat());
            values.put(COL_BENTUK_OBAT, obat.getBentukObat());
            values.put(COL_DOSIS, obat.getDosis());
            values.put(COL_JAM_MINUM, obat.getJamMinum());
            values.put(COL_STATUS_MAKAN, obat.getStatusMakan());
            values.put(COL_FREKUENSI, obat.getFrekuensi());
            values.put(COL_PERSEDIAAN, obat.getPersediaan());
            values.put(COL_TANGGAL_MULAI, obat.getTanggalMulai());

            long result = db.insert(TABLE_OBAT, null, values);

            if (result != -1) {
                Log.d(TAG, "✅ Obat inserted with ID: " + result + " - " + obat.getNamaObat());
            } else {
                Log.e(TAG, "❌ Failed to insert obat: " + obat.getNamaObat());
            }

            return result;
        } catch (Exception e) {
            Log.e(TAG, "❌ Exception in addObat", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public List<obat> getAllObat() {
        List<obat> obatList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_OBAT, null, null, null, null, null, COL_ID + " DESC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    obat obat = new obat(
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_BENTUK_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSIS)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_MINUM)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS_MAKAN)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_FREKUENSI)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_PERSEDIAAN)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL_MULAI))
                    );
                    obat.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    obatList.add(obat);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "✅ Retrieved " + obatList.size() + " obat records");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getAllObat", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return obatList;
    }

    public obat getObatById(int obatId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        obat obat = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_OBAT, null, COL_ID + "=?",
                    new String[]{String.valueOf(obatId)}, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                obat = new obat(
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_BENTUK_OBAT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSIS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_MINUM)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS_MAKAN)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_FREKUENSI)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_PERSEDIAAN)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL_MULAI))
                );
                obat.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getObatById", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return obat;
    }

    public int updateObat(obat obat) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_NAMA_OBAT, obat.getNamaObat());
            values.put(COL_BENTUK_OBAT, obat.getBentukObat());
            values.put(COL_DOSIS, obat.getDosis());
            values.put(COL_JAM_MINUM, obat.getJamMinum());
            values.put(COL_STATUS_MAKAN, obat.getStatusMakan());
            values.put(COL_FREKUENSI, obat.getFrekuensi());
            values.put(COL_PERSEDIAAN, obat.getPersediaan());
            values.put(COL_TANGGAL_MULAI, obat.getTanggalMulai());

            int rowsAffected = db.update(TABLE_OBAT, values, COL_ID + " = ?",
                    new String[]{String.valueOf(obat.getId())});

            Log.d(TAG, "✅ Updated " + rowsAffected + " obat record(s)");
            return rowsAffected;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in updateObat", e);
            return 0;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public int deleteObat(int obatId) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();

            // Hapus notifikasi terkait dulu
            int notifDeleted = db.delete(TABLE_NOTIFIKASI, COL_OBAT_ID + " = ?",
                    new String[]{String.valueOf(obatId)});

            // Hapus obat
            int obatDeleted = db.delete(TABLE_OBAT, COL_ID + " = ?",
                    new String[]{String.valueOf(obatId)});

            Log.d(TAG, "✅ Deleted " + obatDeleted + " obat, " + notifDeleted + " notifikasi");
            return obatDeleted;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in deleteObat", e);
            return 0;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ========================================
    // NOTIFIKASI OPERATIONS
    // ========================================

    public long addNotifikasi(notifikasi notifikasi) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_OBAT_ID, notifikasi.getObatId());
            values.put(COL_NAMA_OBAT, notifikasi.getNamaObat());
            values.put(COL_JAM_NOTIFIKASI, notifikasi.getJamNotifikasi());
            values.put(COL_STATUS_AKTIF, notifikasi.isStatusAktif() ? 1 : 0);

            long result = db.insert(TABLE_NOTIFIKASI, null, values);

            if (result != -1) {
                Log.d(TAG, "✅ Notifikasi inserted with ID: " + result + " - " + notifikasi.getNamaObat());
            } else {
                Log.e(TAG, "❌ Failed to insert notifikasi");
            }

            return result;
        } catch (Exception e) {
            Log.e(TAG, "❌ Exception in addNotifikasi", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public List<notifikasi> getAllNotifikasi() {
        List<notifikasi> notifikasiList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_NOTIFIKASI, null, null, null, null, null, COL_JAM_NOTIFIKASI + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    notifikasi notif = new notifikasi(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBAT_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_NOTIFIKASI)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATUS_AKTIF)) == 1
                    );
                    notif.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    notifikasiList.add(notif);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "✅ Retrieved " + notifikasiList.size() + " notifikasi records");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getAllNotifikasi", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return notifikasiList;
    }

    public List<notifikasi> getActiveNotifikasi() {
        List<notifikasi> notifikasiList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_NOTIFIKASI, null, COL_STATUS_AKTIF + "=1",
                    null, null, null, COL_JAM_NOTIFIKASI + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    notifikasi notif = new notifikasi(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBAT_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_NOTIFIKASI)),
                            true
                    );
                    notif.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    notifikasiList.add(notif);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "✅ Retrieved " + notifikasiList.size() + " active notifikasi");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getActiveNotifikasi", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return notifikasiList;
    }

    public int updateNotifikasi(notifikasi notifikasi) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_STATUS_AKTIF, notifikasi.isStatusAktif() ? 1 : 0);

            int rowsAffected = db.update(TABLE_NOTIFIKASI, values, COL_ID + " = ?",
                    new String[]{String.valueOf(notifikasi.getId())});

            Log.d(TAG, "✅ Updated " + rowsAffected + " notifikasi record(s) - Status: " + notifikasi.isStatusAktif());
            return rowsAffected;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in updateNotifikasi", e);
            return 0;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public int deleteNotifikasi(int notifikasiId) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rowsDeleted = db.delete(TABLE_NOTIFIKASI, COL_ID + " = ?",
                    new String[]{String.valueOf(notifikasiId)});

            Log.d(TAG, "✅ Deleted " + rowsDeleted + " notifikasi record(s)");
            return rowsDeleted;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in deleteNotifikasi", e);
            return 0;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ========================================
    // RIWAYAT KONSUMSI OPERATIONS
    // ========================================

    public long addRiwayat(RiwayatKonsumsi riwayat) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_NAMA_OBAT, riwayat.getNamaObat());
            values.put(COL_JAM_KONSUMSI, riwayat.getJamKonsumsi());
            values.put(COL_DOSIS, riwayat.getDosis());
            values.put(COL_SISA_KONSUMSI, riwayat.getSisaKonsumsi());
            values.put(COL_TANGGAL, riwayat.getTanggal());

            long result = db.insert(TABLE_RIWAYAT, null, values);

            if (result != -1) {
                Log.d(TAG, "✅ Riwayat inserted with ID: " + result + " - " + riwayat.getNamaObat());
            } else {
                Log.e(TAG, "❌ Failed to insert riwayat");
            }

            return result;
        } catch (Exception e) {
            Log.e(TAG, "❌ Exception in addRiwayat", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public List<RiwayatKonsumsi> getAllRiwayat() {
        List<RiwayatKonsumsi> riwayatList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_RIWAYAT, null, null, null, null, null, COL_ID + " DESC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    RiwayatKonsumsi riwayat = new RiwayatKonsumsi(
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_KONSUMSI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSIS)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_SISA_KONSUMSI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL))
                    );
                    riwayat.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    riwayatList.add(riwayat);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "✅ Retrieved " + riwayatList.size() + " riwayat records");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getAllRiwayat", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return riwayatList;
    }

    public List<RiwayatKonsumsi> getRiwayatByBulan(int bulan) {
        List<RiwayatKonsumsi> riwayatList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();

            // Query untuk format dd/MM/yyyy (posisi bulan di karakter 4-5)
            String query = "SELECT * FROM " + TABLE_RIWAYAT +
                    " WHERE substr(" + COL_TANGGAL + ", 4, 2) = ?" +
                    " ORDER BY " + COL_ID + " DESC";

            cursor = db.rawQuery(query, new String[]{String.format("%02d", bulan)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    RiwayatKonsumsi riwayat = new RiwayatKonsumsi(
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_KONSUMSI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSIS)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_SISA_KONSUMSI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL))
                    );
                    riwayat.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    riwayatList.add(riwayat);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "✅ Retrieved " + riwayatList.size() + " riwayat for month " + bulan);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getRiwayatByBulan", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return riwayatList;
    }

    public List<RiwayatKonsumsi> getRiwayatByTanggal(String tanggal) {
        List<RiwayatKonsumsi> riwayatList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_RIWAYAT, null, COL_TANGGAL + "=?",
                    new String[]{tanggal}, null, null, COL_ID + " DESC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    RiwayatKonsumsi riwayat = new RiwayatKonsumsi(
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OBAT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_JAM_KONSUMSI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSIS)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COL_SISA_KONSUMSI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL))
                    );
                    riwayat.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                    riwayatList.add(riwayat);
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "✅ Retrieved " + riwayatList.size() + " riwayat for date " + tanggal);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getRiwayatByTanggal", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return riwayatList;
    }

    public int deleteRiwayat(int riwayatId) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rowsDeleted = db.delete(TABLE_RIWAYAT, COL_ID + " = ?",
                    new String[]{String.valueOf(riwayatId)});

            Log.d(TAG, "✅ Deleted " + rowsDeleted + " riwayat record(s)");
            return rowsDeleted;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in deleteRiwayat", e);
            return 0;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    public int deleteAllRiwayat() {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rowsDeleted = db.delete(TABLE_RIWAYAT, null, null);

            Log.d(TAG, "✅ Deleted all " + rowsDeleted + " riwayat records");
            return rowsDeleted;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in deleteAllRiwayat", e);
            return 0;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    public int getObatCount() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        int count = 0;

        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_OBAT, null);
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getObatCount", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return count;
    }

    public int getActiveNotifikasiCount() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        int count = 0;

        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NOTIFIKASI +
                    " WHERE " + COL_STATUS_AKTIF + "=1", null);
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error in getActiveNotifikasiCount", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return count;
    }

    public boolean updateNotifikasiStatus(int id, boolean status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status_aktif", status ? 1 : 0);

        int result = db.update("notifikasi", values, "id = ?",
                new String[]{String.valueOf(id)});

        return result > 0;
    }

    public void clearAllData() {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            db.delete(TABLE_RIWAYAT, null, null);
            db.delete(TABLE_NOTIFIKASI, null, null);
            db.delete(TABLE_OBAT, null, null);

            Log.d(TAG, "✅ All data cleared from database");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error clearing all data", e);
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }
}