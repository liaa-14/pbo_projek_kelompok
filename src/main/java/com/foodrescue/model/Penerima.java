package com.foodrescue.model;

import com.foodrescue.DataStore;

/** INHERITANCE: Penerima (yang membutuhkan makanan) mewarisi User. */
public class Penerima extends User {
    private String noHp;

    public Penerima(int id, String nama, String email, String password, String noHp) {
        super(id, nama, email, password);
        this.noHp = noHp;
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    
    @Override public String getRole() { return "PENERIMA"; }
    @Override public String getJudulDashboard() { return "Dashboard Penerima"; }
    @Override public String getJudulRiwayat() { return "Riwayat Pengambilan"; }
    @Override public String getJudulStatistik() { return "Total Makanan Diterima"; }
    @Override public String getInfoTambahan() { return "No. HP: " + noHp; }
    @Override public boolean bolehMeminta() { return true; }

    @Override
    public boolean terkait(Permintaan p) {
        return p.getPenerimaId() == getId();
    }

    @Override
    public String toCsv() {
        return getId() + ",PENERIMA," + DataStore.b(getNama()) + "," + getEmail() + "," + getPassword()
                + "," + DataStore.b(noHp) + ",";
    }
}
