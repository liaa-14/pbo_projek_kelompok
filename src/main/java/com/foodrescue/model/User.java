package com.foodrescue.model;

/**
 * ABSTRACTION  : User adalah class abstract (tidak bisa di-new langsung).
 * ENCAPSULATION: atribut private, diakses lewat getter/setter.
 * Subclass: Penyedia dan Penerima (INHERITANCE).
 */
public abstract class User {
    private int id;
    private String nama;
    private String email;
    private String password;

    public User(int id, String nama, String email, String password) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    // Method abstract: wajib di-override subclass (POLYMORPHISM)
    public abstract String getRole();
    public abstract String getJudulDashboard();
    public abstract String getJudulRiwayat();
    public abstract String getJudulStatistik();
    public abstract String getInfoTambahan();
    public abstract boolean bolehMeminta();
    public abstract boolean terkait(Permintaan p);
    public abstract String toCsv();

    // Method biasa yang boleh di-override
    public String getNamaTampil() {
        return nama;
    }
}
