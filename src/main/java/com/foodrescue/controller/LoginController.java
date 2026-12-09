package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Penerima;
import com.foodrescue.model.Penyedia;
import com.foodrescue.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Halaman 1 (El): Login / Register. */
public class LoginController {
    @FXML private Button btnTabLogin, btnTabRegister;
    @FXML private VBox paneLogin, paneRegister;
    @FXML private TextField txtEmail, txtRegNama, txtRegEmail, txtRegExtra1, txtRegExtra2;
    @FXML private PasswordField txtPassword, txtRegPassword;
    @FXML private ComboBox<String> cbRole;
    @FXML private Label lblLoginError, lblRegError, lblRegExtra1, lblRegExtra2;

    @FXML
    private void initialize() {
        cbRole.getItems().addAll("Penyedia Makanan (Restoran / Penjual)", "Penerima Makanan");
        cbRole.getSelectionModel().selectFirst();
        cbRole.valueProperty().addListener((o, a, b) -> aturFormDaftar());
        aturFormDaftar();
        showLogin();
    }

    private boolean isPenyedia() {
        return cbRole.getSelectionModel().getSelectedIndex() == 0;
    }

    private void aturFormDaftar() {
        boolean penyedia = isPenyedia();
        lblRegExtra1.setText(penyedia ? "Nama usaha / restoran" : "Nomor HP");
        for (Node n : new Node[]{lblRegExtra2, txtRegExtra2}) {
            n.setVisible(penyedia);
            n.setManaged(penyedia);
        }
    }

    @FXML private void showLogin() { tampil(true); }
    @FXML private void showRegister() { tampil(false); }

    private void tampil(boolean login) {
        paneLogin.setVisible(login);
        paneLogin.setManaged(login);
        paneRegister.setVisible(!login);
        paneRegister.setManaged(!login);
        btnTabLogin.getStyleClass().remove("tab-button-active");
        btnTabRegister.getStyleClass().remove("tab-button-active");
        (login ? btnTabLogin : btnTabRegister).getStyleClass().add("tab-button-active");
        lblLoginError.setText("");
        lblRegError.setText("");
    }

    @FXML
    private void onLogin() {
        User u = DataStore.login(txtEmail.getText(), txtPassword.getText());
        if (u == null) {
            lblLoginError.setText("Email atau kata sandi salah.");
            return;
        }
        Main.user = u;
        Main.showMain();
    }

    @FXML
    private void onRegister() {
        String nama = txtRegNama.getText().trim();
        String email = txtRegEmail.getText().trim();
        String pw = txtRegPassword.getText();
        String e1 = txtRegExtra1.getText().trim();
        String e2 = txtRegExtra2.getText().trim();
        boolean penyedia = isPenyedia();

        if (nama.isEmpty() || email.isEmpty() || e1.isEmpty() || (penyedia && e2.isEmpty())) {
            lblRegError.setText("Semua kolom wajib diisi.");
        } else if (!email.contains("@")) {
            lblRegError.setText("Format email tidak valid.");
        } else if (pw.length() < 6) {
            lblRegError.setText("Kata sandi minimal 6 karakter.");
        } else if (DataStore.emailTerdaftar(email)) {
            lblRegError.setText("Email sudah terdaftar.");
        } else {
            User baru = penyedia ? new Penyedia(0, nama, email, pw, e1, e2)
                                 : new Penerima(0, nama, email, pw, e1);
            DataStore.tambahUser(baru);
            txtEmail.setText(email);
            txtRegNama.clear(); txtRegEmail.clear(); txtRegPassword.clear();
            txtRegExtra1.clear(); txtRegExtra2.clear();
            tampil(true);
            lblLoginError.setText("Pendaftaran berhasil. Silakan masuk.");
        }
    }
}
