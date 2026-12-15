package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Permintaan;
import com.foodrescue.model.User;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

 /** Halaman Permintaan Masuk untuk Penyedia. */
public class PermintaanMasukController {

    @FXML private TableView<Permintaan> tblPermintaan;

    @FXML private TableColumn<Permintaan, String> colMakanan;
    @FXML private TableColumn<Permintaan, String> colPenerima;
    @FXML private TableColumn<Permintaan, String> colJumlah;
    @FXML private TableColumn<Permintaan, String> colCatatan;
    @FXML private TableColumn<Permintaan, String> colTanggal;
    @FXML private TableColumn<Permintaan, String> colStatus;

    @FXML
    private void initialize() {

        tblPermintaan.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tblPermintaan.setPlaceholder(
                new Label("Belum ada permintaan masuk.")
        );

        colMakanan.setCellValueFactory(c -> {

            Makanan m = DataStore.cariMakanan(
                    c.getValue().getMakananId()
            );

            return new SimpleStringProperty(
                    m == null ? "-" : m.getNama()
            );
        });

        colPenerima.setCellValueFactory(c -> {

            User u = DataStore.cariUser(
                    c.getValue().getPenerimaId()
            );

            return new SimpleStringProperty(
                    u == null ? "-" : u.getNamaTampil()
            );
        });

        colJumlah.setCellValueFactory(c ->
                new SimpleStringProperty(
                        String.valueOf(c.getValue().getJumlah())
                )
        );

        colCatatan.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCatatan())
        );

        colTanggal.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getTanggal())
        );

        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus())
        );

        muat();
    }

    private void muat() {

        tblPermintaan.setItems(
                FXCollections.observableArrayList(
                        DataStore.permintaanUntuk(Main.user).stream()
                                .sorted((a, b) -> b.getId() - a.getId())
                                .toList()
                )
        );

        tblPermintaan.refresh();
    }

    @FXML
    private void onSetujui() {

        Permintaan p = permintaanDipilih();

        if (p == null) {
            return;
        }

        Makanan m = DataStore.cariMakanan(p.getMakananId());

        if (m == null) {
            Main.error("Data makanan tidak ditemukan.");
            return;
        }

        if (!Main.konfirmasi(
                "Setujui permintaan " + p.getJumlah()
                + " " + m.getSatuan()
                + " \"" + m.getNama() + "\"?"
        )) {
            return;
        }

        // Periksa kembali ketersediaan makanan
        if (!m.bisaDiminta()) {

            Main.error(
                    "Makanan sudah tidak tersedia ("
                    + m.getStatusTampil() + ")."
            );

            return;
        }

        // Periksa jumlah stok terbaru
        if (m.getJumlah() < p.getJumlah()) {

            Main.error(
                    "Stok makanan (" + m.getJumlah()
                    + ") kurang dari jumlah diminta."
            );

            return;
        }

        // Kurangi stok setelah permintaan disetujui
        m.setJumlah(m.getJumlah() - p.getJumlah());

        p.setStatus(Permintaan.DISETUJUI);

        DataStore.simpanMakanan();
        DataStore.simpanPermintaan();

        Main.info("Permintaan berhasil disetujui.");

        muat();
    }

    @FXML
    private void onTolak() {

        Permintaan p = permintaanDipilih();

        if (p == null) {
            return;
        }

        if (!Main.konfirmasi("Tolak permintaan ini?")) {
            return;
        }

        p.setStatus(Permintaan.DITOLAK);

        DataStore.simpanPermintaan();

        Main.info("Permintaan berhasil ditolak.");

        muat();
    }

    private Permintaan permintaanDipilih() {

        Permintaan p = tblPermintaan.getSelectionModel()
                .getSelectedItem();

        if (p == null) {

            Main.error(
                    "Pilih permintaan pada tabel terlebih dahulu."
            );

            return null;
        }

        if (!p.getStatus().equals(Permintaan.MENUNGGU)) {

            Main.error("Permintaan ini sudah diproses.");

            return null;
        }

        return p;
    }
}
