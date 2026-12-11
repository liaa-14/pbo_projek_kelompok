package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.PasswordUtil;
import com.foodrescue.model.Penerima;
import com.foodrescue.model.Penyedia;
import com.foodrescue.model.User;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Halaman 1 (El): Login / Register. */
public class LoginController {

    private static final String POLA_EMAIL =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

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
        // pesan hilang begitu pengguna mulai mengetik lagi
        txtEmail.textProperty().addListener((o, a, b) -> lblLoginError.setText(""));
        txtPassword.textProperty().addListener((o, a, b) -> lblLoginError.setText(""));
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

    @FXML
    private void showLogin() {
        tampil(true);
    }

    @FXML
    private void showRegister() {
        tampil(false);
    }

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

    /** Tampilkan pesan di form login: hijau jika sukses, merah jika gagal. */
    private void pesanLogin(String pesan, boolean sukses) {
        lblLoginError.getStyleClass().removeAll("error-text", "success-text");
        lblLoginError.getStyleClass().add(sukses ? "success-text" : "error-text");
        lblLoginError.setText(pesan);
    }

    @FXML
    private void onLogin() {
        User u = DataStore.login(txtEmail.getText(), txtPassword.getText());
        if (u == null) {
            pesanLogin("Email atau kata sandi salah.", false);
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

        if (nama.isEmpty() || email.isEmpty() || e1.isEmpty() || pw.isBlank()
                || (penyedia && e2.isEmpty())) {
            lblRegError.setText("Semua kolom wajib diisi.");
        } else if (!email.matches(POLA_EMAIL)) {
            lblRegError.setText("Format email tidak valid.");
        } else if (pw.length() < 6) {
            lblRegError.setText("Kata sandi minimal 6 karakter.");
        } else if (DataStore.emailTerdaftar(email)) {
            lblRegError.setText("Email sudah terdaftar.");
        } else {
            String hash = PasswordUtil.hash(pw);
            User baru = penyedia ? new Penyedia(0, nama, email, hash, e1, e2)
                    : new Penerima(0, nama, email, hash, e1);
            DataStore.tambahUser(baru);
            txtRegNama.clear();
            txtRegEmail.clear();
            txtRegPassword.clear();
            txtRegExtra1.clear();
            txtRegExtra2.clear();
            tampil(true);
            txtPassword.clear();
            txtEmail.setText(email);
            pesanLogin("Pendaftaran berhasil. Silakan masuk.", true);
        }
    }
}