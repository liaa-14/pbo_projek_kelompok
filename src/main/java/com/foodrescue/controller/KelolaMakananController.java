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

        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJumlah() + " " + c.getValue().getSatuan()));
        colBatas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBatas()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        colPmMakanan.setCellValueFactory(c -> new SimpleStringProperty(DataStore.cariMakanan(c.getValue().getMakananId()).getNama()));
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
                DataStore.makanan.stream().filter(m -> m.getPenyediaId() == Main.user.getId()).toList()));
        tblPermintaan.setItems(FXCollections.observableArrayList(DataStore.permintaanUntuk(Main.user)));
        tblMakanan.refresh();
        tblPermintaan.refresh();
    }

    @FXML private void onTambah() { Main.goTo("input_makanan"); }

    @FXML
    private void onUbahStatus() {
        Makanan m = tblMakanan.getSelectionModel().getSelectedItem();
        if (m == null) { Main.error("Pilih makanan pada tabel terlebih dahulu."); return; }
        if (m.getStatus().equals(Makanan.TERSEDIA)) {
            m.setStatus(Makanan.DIAMBIL);
        } else if (m.getJumlah() > 0) {
            m.setStatus(Makanan.TERSEDIA);
        } else {
            Main.error("Jumlah makanan 0, tidak bisa ditandai tersedia.");
            return;
        }
        DataStore.simpanMakanan();
        muat();
    }

    @FXML
    private void onHapus() {
        Makanan m = tblMakanan.getSelectionModel().getSelectedItem();
        if (m == null) { Main.error("Pilih makanan pada tabel terlebih dahulu."); return; }
        boolean adaPermintaan = DataStore.permintaan.stream().anyMatch(p -> p.getMakananId() == m.getId());
        if (adaPermintaan) {
            Main.error("Makanan ini sudah punya permintaan, tidak bisa dihapus.");
        } else if (Main.konfirmasi("Hapus makanan \"" + m.getNama() + "\"?")) {
            DataStore.makanan.remove(m);
            DataStore.simpanMakanan();
            muat();
        }
    }

    @FXML
    private void onSetujui() {
        Permintaan p = tblPermintaan.getSelectionModel().getSelectedItem();
        if (p == null) { Main.error("Pilih permintaan pada tabel terlebih dahulu."); return; }
        if (!p.getStatus().equals("Menunggu")) { Main.error("Permintaan ini sudah diproses."); return; }
        Makanan m = DataStore.cariMakanan(p.getMakananId());
        if (p.getJumlah() > m.getJumlah()) {
            Main.error("Stok makanan (" + m.getJumlah() + ") kurang dari jumlah diminta.");
            return;
        }
        m.setJumlah(m.getJumlah() - p.getJumlah());   // stok berkurang
        p.setStatus("Disetujui");
        DataStore.simpanMakanan();
        DataStore.simpanPermintaan();
        muat();
    }

    @FXML
    private void onTolak() {
        Permintaan p = tblPermintaan.getSelectionModel().getSelectedItem();
        if (p == null) { Main.error("Pilih permintaan pada tabel terlebih dahulu."); return; }
        if (!p.getStatus().equals("Menunggu")) { Main.error("Permintaan ini sudah diproses."); return; }
        p.setStatus("Ditolak");
        DataStore.simpanPermintaan();
        muat();
    }
}
