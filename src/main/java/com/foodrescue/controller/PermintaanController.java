package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Permintaan;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/** Halaman 6 (Odi): Form permintaan pengambilan makanan. */
public class PermintaanController {
    @FXML private Label lblMakanan, lblInfo, lblError;
    @FXML private TextField txtJumlah;
    @FXML private TextArea txtCatatan;

    private final Makanan makanan = Main.makananDipilih;

    @FXML
    private void initialize() {
        lblMakanan.setText(makanan.getNama());
        lblInfo.setText("Tersedia " + makanan.getJumlah() + " " + makanan.getSatuan()
                + "  |  Batas konsumsi: " + makanan.getBatas() + "  |  Ambil di: " + makanan.getLokasi());
        txtJumlah.setText("1");
    }

    @FXML
    private void onKirim() {
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah < 1 || jumlah > makanan.getJumlah()) {
                lblError.setText("Jumlah harus antara 1 dan " + makanan.getJumlah() + ".");
                return;
            }
            Permintaan p = new Permintaan(0, makanan.getId(), Main.user.getId(), jumlah,
                    DataStore.b(txtCatatan.getText()), LocalDate.now().toString(), "Menunggu");
            DataStore.tambahPermintaan(p);
            Main.info("Permintaan terkirim, menunggu persetujuan penyedia.");
            Main.goTo("riwayat");
        } catch (NumberFormatException e) {
            lblError.setText("Jumlah harus berupa angka.");
        }
    }

    @FXML private void onBatal() { Main.goTo("detail_makanan"); }
}
