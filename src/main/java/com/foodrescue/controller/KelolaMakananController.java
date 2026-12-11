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

/** Halaman 4 (Dinata): Kelola makanan + proses permintaan masuk. */
public class KelolaMakananController {

    @FXML private TableView<Makanan> tblMakanan;
    @FXML private TableColumn<Makanan, String> colNama, colJumlah, colBatas, colStatus;
    @FXML private TableView<Permintaan> tblPermintaan;
    @FXML private TableColumn<Permintaan, String> colPmMakanan, colPmPenerima, colPmJumlah, colPmCatatan, colPmStatus;

    @FXML
    private void initialize() {
        tblMakanan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblPermintaan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblMakanan.setPlaceholder(new Label("Belum ada makanan. Klik + Tambah Makanan."));
        tblPermintaan.setPlaceholder(new Label("Belum ada permintaan masuk."));

        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJumlah() + " " + c.getValue().getSatuan()));
        colBatas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBatas()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusTampil()));

        colPmMakanan.setCellValueFactory(c -> {
            Makanan m = DataStore.cariMakanan(c.getValue().getMakananId());
            return new SimpleStringProperty(m == null ? "-" : m.getNama());
        });
        colPmPenerima.setCellValueFactory(c -> {
            User u = DataStore.cariUser(c.getValue().getPenerimaId());
            return new SimpleStringProperty(u == null ? "-" : u.getNamaTampil());
        });
        colPmJumlah.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getJumlah())));
        colPmCatatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCatatan()));
        colPmStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        muat();
    }

    private void muat() {
        tblMakanan.setItems(FXCollections.observableArrayList(
                DataStore.getMakanan().stream()
                        .filter(m -> m.getPenyediaId() == Main.user.getId())
                        .toList()));
        tblPermintaan.setItems(FXCollections.observableArrayList(
                DataStore.permintaanUntuk(Main.user)));
        tblMakanan.refresh();
        tblPermintaan.refresh();
    }

    @FXML
    private void onTambah() {
        Main.goTo("input_makanan");
    }

    private boolean adaMenunggu(Makanan m) {
        return DataStore.getPermintaan().stream()
                .anyMatch(p -> p.getMakananId() == m.getId()
                        && p.getStatus().equals(Permintaan.MENUNGGU));
    }

    @FXML
    private void onEdit() {
        Makanan m = tblMakanan.getSelectionModel().getSelectedItem();
        if (m == null) {
            Main.error("Pilih makanan pada tabel terlebih dahulu.");
            return;
        }
        Main.makananEdit = m;
        Main.goTo("input_makanan");
    }

    @FXML
    private void onUbahStatus() {
        Makanan m = tblMakanan.getSelectionModel().getSelectedItem();
        if (m == null) {
            Main.error("Pilih makanan pada tabel terlebih dahulu.");
            return;
        }
        String statusBaru = m.getStatus().equals(Makanan.TERSEDIA)
                ? Makanan.DIAMBIL : Makanan.TERSEDIA;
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
        String pesan = "Ubah status \"" + m.getNama() + "\" menjadi " + statusBaru + "?";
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
        Makanan m = tblMakanan.getSelectionModel().getSelectedItem();
        if (m == null) {
            Main.error("Pilih makanan pada tabel terlebih dahulu.");
            return;
        }
        boolean adaPermintaan = DataStore.getPermintaan().stream()
                .anyMatch(p -> p.getMakananId() == m.getId());
        if (adaPermintaan) {
            Main.error("Makanan ini sudah punya permintaan, tidak bisa dihapus.");
        } else if (Main.konfirmasi("Hapus makanan \"" + m.getNama() + "\"?")) {
            DataStore.hapusMakanan(m);
            muat();
        }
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
        if (!Main.konfirmasi("Setujui permintaan " + p.getJumlah() + " " + m.getSatuan()
                + " \"" + m.getNama() + "\"?")) {
            return;
        }
        // cek kondisi terbaru tepat sebelum stok dikurangi
        if (!m.bisaDiminta()) {
            Main.error("Makanan sudah tidak tersedia (" + m.getStatusTampil() + ").");
            return;
        }
        if (m.getJumlah() < p.getJumlah()) {
            Main.error("Stok makanan (" + m.getJumlah() + ") kurang dari jumlah diminta.");
            return;
        }
        m.setJumlah(m.getJumlah() - p.getJumlah()); // stok berkurang
        p.setStatus(Permintaan.DISETUJUI);
        DataStore.simpanMakanan();
        DataStore.simpanPermintaan();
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
        muat();
    }

    /** Permintaan terpilih yang masih Menunggu, atau null (dengan pesan). */
    private Permintaan permintaanDipilih() {
        Permintaan p = tblPermintaan.getSelectionModel().getSelectedItem();
        if (p == null) {
            Main.error("Pilih permintaan pada tabel terlebih dahulu.");
            return null;
        }
        if (!p.getStatus().equals(Permintaan.MENUNGGU)) {
            Main.error("Permintaan ini sudah diproses.");
            return null;
        }
        return p;
    }
}