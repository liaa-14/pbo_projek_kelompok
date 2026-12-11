package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Permintaan;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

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
                + " | Batas konsumsi: " + makanan.getBatas() + " | Ambil di: " + makanan.getLokasi());
        txtJumlah.setText("1");
    }

    @FXML
    private void onKirim() {
        try {
            // ambil data terbaru, bukan data saat halaman dibuka
            Makanan terbaru = DataStore.cariMakanan(makanan.getId());
            if (terbaru == null || !terbaru.bisaDiminta()) {
                lblError.setText("Makanan sudah tidak tersedia atau kedaluwarsa.");
                return;
            }

            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah < 1 || jumlah > terbaru.getJumlah()) {
                lblError.setText("Jumlah harus antara 1 dan " + terbaru.getJumlah() + ".");
                return;
            }

            boolean ganda = DataStore.getPermintaan().stream().anyMatch(p ->
                    p.getPenerimaId() == Main.user.getId()
                            && p.getMakananId() == terbaru.getId()
                            && p.getStatus().equals(Permintaan.MENUNGGU));
            if (ganda) {
                lblError.setText("Anda masih punya permintaan Menunggu untuk makanan ini.");
                return;
            }

            if (!Main.konfirmasi("Kirim permintaan ini?\n\n"
                    + "Makanan : " + terbaru.getNama() + "\n"
                    + "Jumlah : " + jumlah + " " + terbaru.getSatuan() + "\n"
                    + "Lokasi : " + terbaru.getLokasi())) {
                return;
            }

            DataStore.tambahPermintaan(new Permintaan(0, terbaru.getId(), Main.user.getId(),
                    jumlah, DataStore.b(txtCatatan.getText()),
                    LocalDate.now().toString(), Permintaan.MENUNGGU));
            Main.info("Permintaan terkirim. Pantau statusnya di halaman Riwayat.");
            Main.goTo("riwayat");
        } catch (NumberFormatException e) {
            lblError.setText("Jumlah harus berupa angka.");
        }
    }

    @FXML
    private void onBatal() {
        Main.goTo("detail_makanan");
    }
}