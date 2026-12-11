package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Penerima;
import com.foodrescue.model.Penyedia;
import com.foodrescue.model.Permintaan;
import com.foodrescue.model.User;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Halaman 8 (Lia): Profil & statistik. */
public class ProfilController {

    @FXML private Label lblInisial, lblNama, lblRole, lblEmail, lblInfo;
    @FXML private Label lblStatJudul, lblStat, lblTransaksi, lblMenunggu;
    @FXML private Label lblExtra1, lblExtra2, lblError;
    @FXML private TextField txtNama, txtExtra1, txtExtra2;

    @FXML
    private void initialize() {
        User u = Main.user;
        lblInisial.setText(u.getNama().substring(0, 1).toUpperCase());
        lblNama.setText(u.getNamaTampil());
        lblRole.setText(u.getRole());
        lblEmail.setText(u.getEmail());
        lblInfo.setText(u.getInfoTambahan());

        List<Permintaan> daftar = DataStore.permintaanUntuk(u);
        long menunggu = daftar.stream()
                .filter(p -> p.getStatus().equals(Permintaan.MENUNGGU))
                .count();

        lblStatJudul.setText(u.getJudulStatistik());
        lblStat.setText(totalPerSatuan(daftar));
        lblTransaksi.setText(String.valueOf(daftar.size()));
        lblMenunggu.setText(String.valueOf(menunggu));

        isiFormEdit();
    }

    /** Total yang disetujui, dipisah per satuan. Contoh: "5 porsi, 2 bungkus". */
    private String totalPerSatuan(List<Permintaan> daftar) {
        Map<String, Integer> total = new LinkedHashMap<>();
        for (Permintaan p : daftar) {
            if (!p.getStatus().equals(Permintaan.DISETUJUI)) {
                continue;
            }
            Makanan m = DataStore.cariMakanan(p.getMakananId());
            if (m != null) {
                total.merge(m.getSatuan(), p.getJumlah(), Integer::sum);
            }
        }
        if (total.isEmpty()) {
            return "Belum ada";
        }
        return total.entrySet().stream()
                .map(e -> e.getValue() + " " + e.getKey())
                .collect(Collectors.joining(", "));
    }

    private void isiFormEdit() {
        txtNama.setText(Main.user.getNama());
        boolean penyedia = Main.user instanceof Penyedia;
        lblExtra1.setText(penyedia ? "Nama usaha / restoran" : "Nomor HP");
        lblExtra2.setVisible(penyedia);
        lblExtra2.setManaged(penyedia);
        txtExtra2.setVisible(penyedia);
        txtExtra2.setManaged(penyedia);

        if (Main.user instanceof Penyedia p) {
            txtExtra1.setText(p.getNamaUsaha());
            txtExtra2.setText(p.getAlamat());
        } else if (Main.user instanceof Penerima r) {
            txtExtra1.setText(r.getNoHp());
        }
    }

    @FXML
    private void onSimpanProfil() {
        String nama = DataStore.b(txtNama.getText());
        String e1 = DataStore.b(txtExtra1.getText());
        String e2 = DataStore.b(txtExtra2.getText());

        if (nama.isEmpty() || e1.isEmpty()
                || (Main.user instanceof Penyedia && e2.isEmpty())) {
            lblError.setText("Semua kolom wajib diisi.");
            return;
        }

        Main.user.setNama(nama);
        if (Main.user instanceof Penyedia p) {
            p.setNamaUsaha(e1);
            p.setAlamat(e2);
        } else if (Main.user instanceof Penerima r) {
            r.setNoHp(e1);
        }

        DataStore.simpanUsers();
        Main.info("Profil berhasil diperbarui.");
        Main.showMain(); // muat ulang supaya nama di sidebar ikut berubah
        Main.goTo("profil");
    }
}