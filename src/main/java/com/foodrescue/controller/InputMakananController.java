package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Halaman 3 (Dinata): Form input makanan berlebih. */
public class InputMakananController {
    @FXML private TextField txtNama, txtJumlah, txtJam, txtLokasi;
    @FXML private ComboBox<String> cbSatuan;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea txtDeskripsi;
    @FXML private Label lblError;

    @FXML
    private void initialize() {
        cbSatuan.getItems().addAll("porsi", "kotak", "bungkus", "buah", "kg", "liter");
        cbSatuan.getSelectionModel().selectFirst();
        dpTanggal.setValue(LocalDate.now());
        txtJam.setText("20:00");
        txtJumlah.setText("1");
    }

    @FXML
    private void onReset() {
        txtNama.clear();
        txtJumlah.setText("1");
        txtLokasi.clear();
        txtDeskripsi.clear();
        txtJam.setText("20:00");
        dpTanggal.setValue(LocalDate.now());
        lblError.setText("");
    }

    @FXML
    private void onSimpan() {
        try {
            String nama = txtNama.getText().trim();
            String lokasi = txtLokasi.getText().trim();
            if (nama.isEmpty() || lokasi.isEmpty()) {
                lblError.setText("Nama makanan dan lokasi wajib diisi.");
                return;
            }
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) {
                lblError.setText("Jumlah harus lebih dari 0.");
                return;
            }
            LocalTime jam = LocalTime.parse(txtJam.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
            String batas = dpTanggal.getValue() + " " + jam.format(DateTimeFormatter.ofPattern("HH:mm"));

            Makanan m = new Makanan(0, Main.user.getId(), nama, jumlah, cbSatuan.getValue(),
                    batas, lokasi, txtDeskripsi.getText(), Makanan.TERSEDIA);
            DataStore.tambahMakanan(m);
            Main.info("Makanan berhasil ditambahkan.");
            Main.goTo("kelola_makanan");
        } catch (NumberFormatException e) {
            lblError.setText("Jumlah harus berupa angka.");
        } catch (Exception e) {
            lblError.setText("Format jam salah. Contoh: 20:30");
        }
    }
}
