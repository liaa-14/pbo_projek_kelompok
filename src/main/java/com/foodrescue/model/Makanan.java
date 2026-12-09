package com.foodrescue.model;

import com.foodrescue.DataStore;

/** Data makanan berlebih. Atribut private (ENCAPSULATION). */
public class Makanan {
    public static final String TERSEDIA = "Tersedia";
    public static final String DIAMBIL = "Sudah Diambil";

    private int id;
    private int penyediaId;
    private String nama;
    private int jumlah;
    private String satuan;
    private String batas;      // contoh: 2026-12-31 21:00
    private String lokasi;
    private String deskripsi;
    private String status;

    public Makanan(int id, int penyediaId, String nama, int jumlah, String satuan,
                   String batas, String lokasi, String deskripsi, String status) {
        this.id = id;
        this.penyediaId = penyediaId;
        this.nama = nama;
        this.jumlah = jumlah;
        this.satuan = satuan;
        this.batas = batas;
        this.lokasi = lokasi;
        this.deskripsi = deskripsi;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPenyediaId() { return penyediaId; }
    public String getNama() { return nama; }
    public int getJumlah() { return jumlah; }
    public String getSatuan() { return satuan; }
    public String getBatas() { return batas; }
    public String getLokasi() { return lokasi; }
    public String getDeskripsi() { return deskripsi; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** Setter dengan validasi; jika jumlah 0 otomatis berstatus Sudah Diambil. */
    public void setJumlah(int jumlah) {
        if (jumlah < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
        }
        this.jumlah = jumlah;
        if (jumlah == 0) {
            status = DIAMBIL;
        }
    }

    public boolean isTersedia() {
        return status.equals(TERSEDIA) && jumlah > 0;
    }

    public String toCsv() {
        return id + "," + penyediaId + "," + DataStore.b(nama) + "," + jumlah + "," + DataStore.b(satuan)
                + "," + batas + "," + DataStore.b(lokasi) + "," + DataStore.b(deskripsi) + "," + status;
    }
}
