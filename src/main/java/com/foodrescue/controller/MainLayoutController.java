package com.foodrescue.controller;

import com.foodrescue.Main;
import com.foodrescue.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.List;

/** Kerangka utama: sidebar menu + area konten. */
public class MainLayoutController {

    @FXML private StackPane contentPane;

    @FXML private Button btnDashboard, btnInput, btnKelola;
    @FXML private Button btnPermintaanMasuk, btnRiwayat, btnProfil;

    @FXML private Label lblNama, lblRole;

    @FXML
    private void initialize() {
        User user = Main.user;

        lblNama.setText(user.getNamaTampil());
        lblRole.setText(user.getRole());
        btnRiwayat.setText(user.getJudulRiwayat());

        // Menu pengelolaan hanya untuk penyedia
        boolean penyedia = !user.bolehMeminta();

        for (Button b : List.of(
                btnInput, btnKelola, btnPermintaanMasuk
        )) {
            b.setVisible(penyedia);
            b.setManaged(penyedia);
        }
    }

    public void setContent(Node halaman, String nama) {
        contentPane.getChildren().setAll(halaman);

        for (Button b : List.of(
                btnDashboard,
                btnInput,
                btnKelola,
                btnPermintaanMasuk,
                btnRiwayat,
                btnProfil
        )) {
            b.getStyleClass().remove("nav-button-active");
        }

        Button aktif = switch (nama) {
            case "input_makanan" -> btnInput;
            case "kelola_makanan" -> btnKelola;
            case "permintaan_masuk" -> btnPermintaanMasuk;
            case "riwayat" -> btnRiwayat;
            case "profil" -> btnProfil;
            default -> btnDashboard;
        };

        aktif.getStyleClass().add("nav-button-active");
    }

    @FXML
    private void onDashboard() {
        Main.goTo("dashboard");
    }

    @FXML
    private void onInput() {
        Main.goTo("input_makanan");
    }

    @FXML
    private void onKelola() {
        Main.goTo("kelola_makanan");
    }

    @FXML
    private void onPermintaanMasuk() {
        Main.goTo("permintaan_masuk");
    }

    @FXML
    private void onRiwayat() {
        Main.goTo("riwayat");
    }

    @FXML
    private void onProfil() {
        Main.goTo("profil");
    }

    @FXML
    private void onLogout() {
        Main.showLogin();
    }
}
