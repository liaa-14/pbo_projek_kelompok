package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Permintaan;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

 /** Halaman Kelola Makanan. */
public class KelolaMakananController {

    @FXML private TableView<Makanan> tblMakanan;

    @FXML private TableColumn<Makanan, String> colNama;
    @FXML private TableColumn<Makanan, String> colJumlah;
    @FXML private TableColumn<Makanan, String> colBatas;
    @FXML private TableColumn<Makanan, String> colStatus;

    @FXML
    private void initialize() {

        tblMakanan.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tblMakanan.setPlaceholder(
                new Label("Belum ada makanan. Klik + Tambah Makanan.")
        );

        colNama.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNama())
        );

        colJumlah.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getJumlah() + " "
                        + c.getValue().getSatuan()
                )
        );

        colBatas.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getBatas())
        );

        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatusTampil())
        );

        muat();
    }

    private void muat() {

        tblMakanan.setItems(
                FXCollections.observableArrayList(
                        DataStore.getMakanan().stream()
                                .filter(m ->
                                        m.getPenyediaId() == Main.user.getId()
                                )
                                .toList()
                )
        );

        tblMakanan.refresh();
    }

    @FXML
    private void onTambah() {
        Main.goTo("input_makanan");
    }

    private boolean adaMenunggu(Makanan m) {

        return DataStore.getPermintaan().stream()
                .anyMatch(p ->
                        p.getMakananId() == m.getId()
                        && p.getStatus().equals(Permintaan.MENUNGGU)
                );
    }

    @FXML
    private void onEdit() {

        Makanan m = tblMakanan.getSelectionModel()
                .getSelectedItem();

        if (m == null) {
            Main.error("Pilih makanan pada tabel terlebih dahulu.");
            return;
        }

        Main.makananEdit = m;
        Main.goTo("input_makanan");
    }

    @FXML
    private void onUbahStatus() {

        Makanan m = tblMakanan.getSelectionModel()
                .getSelectedItem();

        if (m == null) {
            Main.error("Pilih makanan pada tabel terlebih dahulu.");
            return;
        }

        String statusBaru = m.getStatus().equals(Makanan.TERSEDIA)
                ? Makanan.DIAMBIL
                : Makanan.TERSEDIA;

        if (statusBaru.equals(Makanan.TERSEDIA)) {

            if (m.getJumlah() <= 0) {
                Main.error("Jumlah makanan 0, tidak bisa ditandai tersedia.");
                return;
            }

            if (m.isKedaluwarsa()) {
                Main.error("Batas konsumsi sudah lewat. Perbarui lewat tombol Edit.");
                return;
            }
        }

        String pesan = "Ubah status \"" + m.getNama()
                + "\" menjadi " + statusBaru + "?";

        if (adaMenunggu(m)) {
            pesan += "\nPerhatian: masih ada permintaan yang Menunggu.";
        }

        if (!Main.konfirmasi(pesan)) {
            return;
        }

        m.setStatus(statusBaru);

        DataStore.simpanMakanan();

        muat();
    }

    @FXML
    private void onHapus() {

        Makanan m = tblMakanan.getSelectionModel()
                .getSelectedItem();

        if (m == null) {
            Main.error("Pilih makanan pada tabel terlebih dahulu.");
            return;
        }

        boolean adaPermintaan = DataStore.getPermintaan().stream()
                .anyMatch(p -> p.getMakananId() == m.getId());

        if (adaPermintaan) {

            Main.error(
                    "Makanan ini sudah punya permintaan, tidak bisa dihapus."
            );

        } else if (Main.konfirmasi(
                "Hapus makanan \"" + m.getNama() + "\"?"
        )) {

            DataStore.hapusMakanan(m);
            muat();
        }
    }
}
