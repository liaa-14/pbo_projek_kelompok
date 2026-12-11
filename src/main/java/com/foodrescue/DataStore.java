package com.foodrescue;

import com.foodrescue.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * "Database" sederhana berbasis file CSV di folder data/.
 * Semua data dimuat ke List saat aplikasi mulai, dan ditulis ulang ke CSV setiap ada perubahan.
 */
public class DataStore {

    public static final List<User> users = new ArrayList<>();
    public static final List<Makanan> makanan = new ArrayList<>();
    public static final List<Permintaan> permintaan = new ArrayList<>();

    private static final String FILE_USER = "data/users.csv";
    private static final String FILE_MAKANAN = "data/makanan.csv";
    private static final String FILE_PERMINTAAN = "data/permintaan.csv";

    static {
        muat();
    }

    /** Hapus koma dan baris baru agar aman disimpan di CSV. */
    public static String b(String s) {
        return s == null ? "" : s.replace(",", " ").replace("\n", " ").replace("\r", " ").trim();
    }

    // ---------- baca / tulis file ----------
    private static List<String[]> baca(String file) {
        List<String[]> hasil = new ArrayList<>();
        try {
            Path p = Paths.get(file);
            if (!Files.exists(p)) {
                return hasil;
            }
            List<String> baris = Files.readAllLines(p);
            for (int i = 1; i < baris.size(); i++) { // baris 0 = header
                if (!baris.get(i).isBlank()) {
                    hasil.add(baris.get(i).split(",", -1));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return hasil;
    }

    private static void tulis(String file, String header, List<String> isi) {
        try {
            Files.createDirectories(Paths.get("data"));
            List<String> semua = new ArrayList<>();
            semua.add(header);
            semua.addAll(isi);
            Files.write(Paths.get(file), semua);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void muat() {
        boolean adaPasswordPolos = false;
        for (String[] f : baca(FILE_USER)) {
            if (!kolomCukup(f, 7, FILE_USER)) {
                continue;
            }
            try {
                int id = Integer.parseInt(f[0].trim());
                String password = f[4];
                if (!PasswordUtil.sudahHash(password)) { // data lama
                    password = PasswordUtil.hash(password);
                    adaPasswordPolos = true;
                }
                if (f[1].equals("PENYEDIA")) {
                    users.add(new Penyedia(id, f[2], f[3], password, f[5], f[6]));
                } else if (f[1].equals("PENERIMA")) {
                    users.add(new Penerima(id, f[2], f[3], password, f[5]));
                } else {
                    lewati(FILE_USER, f);
                }
            } catch (RuntimeException e) {
                lewati(FILE_USER, f);
            }
        }

        for (String[] f : baca(FILE_MAKANAN)) {
            if (!kolomCukup(f, 9, FILE_MAKANAN)) {
                continue;
            }
            try {
                Makanan m = new Makanan(
                        Integer.parseInt(f[0].trim()),
                        Integer.parseInt(f[1].trim()),
                        f[2],
                        Integer.parseInt(f[3].trim()),
                        f[4],
                        f[5],
                        f[6],
                        f[7],
                        f[8].trim()
                );
                m.getWaktuBatas(); // pastikan format tanggal benar
                makanan.add(m);
            } catch (RuntimeException e) {
                lewati(FILE_MAKANAN, f);
            }
        }

        for (String[] f : baca(FILE_PERMINTAAN)) {
            if (!kolomCukup(f, 7, FILE_PERMINTAAN)) {
                continue;
            }
            try {
                permintaan.add(new Permintaan(
                        Integer.parseInt(f[0].trim()),
                        Integer.parseInt(f[1].trim()),
                        Integer.parseInt(f[2].trim()),
                        Integer.parseInt(f[3].trim()),
                        f[4],
                        f[5],
                        f[6].trim()
                ));
            } catch (RuntimeException e) {
                lewati(FILE_PERMINTAAN, f);
            }
        }

        if (adaPasswordPolos) {
            simpanUsers(); // tulis ulang dalam bentuk hash
        }
    }

    private static boolean kolomCukup(String[] f, int minimal, String file) {
        if (f.length >= minimal) {
            return true;
        }
        lewati(file, f);
        return false;
    }

    private static void lewati(String file, String[] f) {
        System.err.println("Baris rusak dilewati di " + file + ": " + String.join(",", f));
    }

    public static void simpanUsers() {
        tulis(FILE_USER, "id,role,nama,email,password,info1,info2",
                users.stream().map(User::toCsv).toList());
    }

    public static void simpanMakanan() {
        tulis(FILE_MAKANAN, "id,penyediaId,nama,jumlah,satuan,batas,lokasi,deskripsi,status",
                makanan.stream().map(Makanan::toCsv).toList());
    }

    public static void simpanPermintaan() {
        tulis(FILE_PERMINTAAN, "id,makananId,penerimaId,jumlah,catatan,tanggal,status",
                permintaan.stream().map(Permintaan::toCsv).toList());
    }

    // ---------- tambah data (id dibuat otomatis) ----------
    public static void tambahUser(User u) {
        u.setId(users.stream().mapToInt(User::getId).max().orElse(0) + 1);
        users.add(u);
        simpanUsers();
    }

    public static void tambahMakanan(Makanan m) {
        m.setId(makanan.stream().mapToInt(Makanan::getId).max().orElse(0) + 1);
        makanan.add(m);
        simpanMakanan();
    }

    public static void tambahPermintaan(Permintaan p) {
        p.setId(permintaan.stream().mapToInt(Permintaan::getId).max().orElse(0) + 1);
        permintaan.add(p);
        simpanPermintaan();
    }

    public static void hapusMakanan(Makanan m) {
        makanan.remove(m);
        simpanMakanan();
    }

    // ---------- akses data (hanya bisa dibaca) ----------
    public static List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public static List<Makanan> getMakanan() {
        return Collections.unmodifiableList(makanan);
    }

    public static List<Permintaan> getPermintaan() {
        return Collections.unmodifiableList(permintaan);
    }

    // ---------- pencarian ----------
    public static User login(String email, String password) {
        String hash = PasswordUtil.hash(password);
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())
                    && u.getPassword().equals(hash)) {
                return u;
            }
        }
        return null;
    }

    public static boolean emailTerdaftar(String email) {
        return users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()));
    }

    public static User cariUser(int id) {
        return users.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }

    public static Makanan cariMakanan(int id) {
        return makanan.stream().filter(m -> m.getId() == id).findFirst().orElse(null);
    }

    /** Daftar permintaan yang terkait dengan user (POLYMORPHISM lewat user.terkait). */
    public static List<Permintaan> permintaanUntuk(User user) {
        return permintaan.stream().filter(user::terkait).toList();
    }
}