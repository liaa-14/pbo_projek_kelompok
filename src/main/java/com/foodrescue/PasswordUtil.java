package com.foodrescue;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Helper hashing kata sandi dengan SHA-256 (bawaan Java 17). */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hasil);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    /** true jika teks sudah berbentuk hash (64 karakter heksadesimal). */
    public static boolean sudahHash(String teks) {
        return teks != null && teks.matches("[0-9a-f]{64}");
    }
}