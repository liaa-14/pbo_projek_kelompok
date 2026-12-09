package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Permintaan;
import com.foodrescue.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.List;

/** Halaman 8 (Lia): Profil & statistik. */
public class ProfilController {
    @FXML private Label lblInisial, lblNama, lblRole, lblEmail, lblInfo;
    @FXML private Label lblStatJudul, lblStat, lblTransaksi, lblMenunggu;

    @FXML
    private void initialize() {
        User u = Main.user;
        lblInisial.setText(u.getNama().substring(0, 1).toUpperCase());
        lblNama.setText(u.getNamaTampil());
        lblRole.setText(u.getRole());
        lblEmail.setText(u.getEmail());
        lblInfo.setText(u.getInfoTambahan());

        List<Permintaan> daftar = DataStore.permintaanUntuk(u);
        int total = 0;
        int menunggu = 0;
        for (Permintaan p : daftar) {
            if (p.getStatus().equals("Disetujui")) total += p.getJumlah();
            if (p.getStatus().equals("Menunggu")) menunggu++;
        }
        lblStatJudul.setText(u.getJudulStatistik());
        lblStat.setText(String.valueOf(total));
        lblTransaksi.setText(String.valueOf(daftar.size()));
        lblMenunggu.setText(String.valueOf(menunggu));
    }
}
