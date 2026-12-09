package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Halaman 5 (Odi): Detail makanan + batas waktu konsumsi. */
public class DetailMakananController {
    @FXML private Label lblNama, lblStatus, lblPenyedia, lblLokasi, lblJumlah, lblBatas, lblDeskripsi, lblInfo;
    @FXML private Button btnMinta;

    @FXML
    private void initialize() {
        Makanan m = Main.makananDipilih;
        User penyedia = DataStore.cariUser(m.getPenyediaId());

        lblNama.setText(m.getNama());
        lblStatus.setText(m.getStatus());
        lblStatus.getStyleClass().addAll("badge", m.isTersedia() ? "badge-ok" : "badge-taken");
        lblPenyedia.setText(penyedia == null ? "-" : penyedia.getNamaTampil());
        lblLokasi.setText(m.getLokasi());
        lblJumlah.setText(m.getJumlah() + " " + m.getSatuan());
        lblBatas.setText(m.getBatas());
        lblDeskripsi.setText(m.getDeskripsi().isBlank() ? "-" : m.getDeskripsi());

        // Tombol minta hanya untuk penerima dan makanan yang masih tersedia
        boolean penerima = Main.user.bolehMeminta();
        btnMinta.setVisible(penerima);
        btnMinta.setManaged(penerima);
        btnMinta.setDisable(!m.isTersedia());
        lblInfo.setText(penerima ? "" : "Anda login sebagai penyedia, hanya dapat melihat detail makanan.");
    }

    @FXML private void onKembali() { Main.goTo("dashboard"); }
    @FXML private void onMinta() { Main.goTo("permintaan"); }
}
