package com.foodrescue.model;

import com.foodrescue.DataStore;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Makanan {

    public static final String TERSEDIA = "Tersedia";
    public static final String DIAMBIL = "Sudah Diambil";
    public static final DateTimeFormatter FORMAT_BATAS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int id;
    private int penyediaId;
    private String nama;
    private int jumlah;
    private String satuan;
    private String batas;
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
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPenyediaId() {
        return penyediaId;
    }

    public String getNama() {
        return nama;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getSatuan() {
        return satuan;
    }

    public String getBatas() {
        return batas;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!TERSEDIA.equals(status) && !DIAMBIL.equals(status)) {
            throw new IllegalArgumentException("Status makanan tidak sah: " + status);
        }
        this.status = status;
    }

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

    public LocalDateTime getWaktuBatas() {
        return LocalDateTime.parse(batas, FORMAT_BATAS);
    }

    public boolean isKedaluwarsa() {
        return !getWaktuBatas().isAfter(LocalDateTime.now());
    }

    public boolean bisaDiminta() {
        return isTersedia() && !isKedaluwarsa();
    }

    public String getStatusTampil() {
        if (jumlah == 0) {
            return "Stok Habis";
        }
        if (status.equals(TERSEDIA) && isKedaluwarsa()) {
            return "Kedaluwarsa";
        }
        return status;
    }

    public void perbarui(String nama, int jumlah, String satuan,
            String batas, String lokasi, String deskripsi) {
        boolean stokTadinyaHabis = this.jumlah == 0;
        this.nama = nama;
        this.satuan = satuan;
        this.batas = batas;
        this.lokasi = lokasi;
        this.deskripsi = deskripsi;
        setJumlah(jumlah);
        if (stokTadinyaHabis && jumlah > 0) {
            status = TERSEDIA;
        }
    }

    public String toCsv() {
        return id + "," + penyediaId + "," + DataStore.b(nama) + "," + jumlah + ","
                + DataStore.b(satuan) + "," + batas + "," + DataStore.b(lokasi) + ","
                + DataStore.b(deskripsi) + "," + status;
    }
}