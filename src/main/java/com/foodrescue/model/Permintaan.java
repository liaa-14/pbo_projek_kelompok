package com.foodrescue.model;

import com.foodrescue.DataStore;

/** Permintaan pengambilan makanan oleh penerima. */
public class Permintaan {

    public static final String MENUNGGU = "Menunggu";
    public static final String DISETUJUI = "Disetujui";
    public static final String DITOLAK = "Ditolak";

    private int id;
    private int makananId;
    private int penerimaId;
    private int jumlah;
    private String catatan;
    private String tanggal;
    private String status; // MENUNGGU / DISETUJUI / DITOLAK

    public Permintaan(int id, int makananId, int penerimaId, int jumlah,
            String catatan, String tanggal, String status) {
        this.id = id;
        this.makananId = makananId;
        this.penerimaId = penerimaId;
        this.jumlah = jumlah;
        this.catatan = catatan;
        this.tanggal = tanggal;
        setStatus(status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMakananId() {
        return makananId;
    }

    public int getPenerimaId() {
        return penerimaId;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getCatatan() {
        return catatan;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getStatus() {
        return status;
    }

    /** Hanya menerima status yang sah (ENCAPSULATION). */
    public void setStatus(String status) {
        if (!MENUNGGU.equals(status) && !DISETUJUI.equals(status)
                && !DITOLAK.equals(status)) {
            throw new IllegalArgumentException("Status permintaan tidak sah: " + status);
        }
        this.status = status;
    }

    public String toCsv() {
        return id + "," + makananId + "," + penerimaId + "," + jumlah + ","
                + DataStore.b(catatan) + "," + tanggal + "," + status;
    }
}