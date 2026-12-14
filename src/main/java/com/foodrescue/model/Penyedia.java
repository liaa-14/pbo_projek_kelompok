package com.foodrescue.model;

import com.foodrescue.DataStore;

/** INHERITANCE: Penyedia (restoran/penjual) mewarisi User. */
public class Penyedia extends User {
    private String namaUsaha;
    private String alamat;

    public Penyedia(int id, String nama, String email, String password, String namaUsaha, String alamat) {
        super(id, nama, email, password);
        this.namaUsaha = namaUsaha;
        this.alamat = alamat;
    }

    public String getNamaUsaha() { return namaUsaha; }
    public String getAlamat() { return alamat; }
    public void setNamaUsaha(String namaUsaha) { this.namaUsaha = namaUsaha; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    @Override public String getRole() { return "PENYEDIA"; }
    @Override public String getJudulDashboard() { return "Dashboard Penyedia"; }
    @Override public String getJudulRiwayat() { return "Riwayat Donasi"; }
    @Override public String getJudulStatistik() { return "Total Makanan Didonasikan"; }
    @Override public String getInfoTambahan() { return namaUsaha + " - " + alamat; }
    @Override public boolean bolehMeminta() { return false; }

    @Override
    public boolean terkait(Permintaan p) {
        Makanan m = DataStore.cariMakanan(p.getMakananId());
        return m != null && m.getPenyediaId() == getId();
    }

    @Override
    public String getNamaTampil() {
        return namaUsaha;
    }

    @Override
    public String toCsv() {
        return getId() + ",PENYEDIA," + DataStore.b(getNama()) + "," + getEmail() + "," + getPassword()
                + "," + DataStore.b(namaUsaha) + "," + DataStore.b(alamat);
    }
}
