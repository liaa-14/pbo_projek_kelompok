package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Permintaan;
import com.foodrescue.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Halaman 7 (Lia): Riwayat donasi (penyedia) / pengambilan (penerima). */
public class RiwayatController {
    @FXML private Label lblJudul;
    @FXML private TableView<Permintaan> tblRiwayat;
    @FXML private TableColumn<Permintaan, String> colTanggal, colMakanan, colPihak, colJumlah, colStatus;

    @FXML
    private void initialize() {
        lblJudul.setText(Main.user.getJudulRiwayat());
        colPihak.setText(Main.user.bolehMeminta() ? "Penyedia" : "Penerima");
        tblRiwayat.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblRiwayat.setPlaceholder(new Label("Belum ada riwayat."));

        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggal()));
        colMakanan.setCellValueFactory(c -> new SimpleStringProperty(DataStore.cariMakanan(c.getValue().getMakananId()).getNama()));
        colPihak.setCellValueFactory(c -> new SimpleStringProperty(namaPihak(c.getValue())));
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getJumlah())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        tblRiwayat.setItems(FXCollections.observableArrayList(
                DataStore.permintaanUntuk(Main.user).stream()
                        .sorted((a, b) -> b.getId() - a.getId()).toList()));
    }

    /** Penerima melihat nama penyedia; penyedia melihat nama penerima. */
    private String namaPihak(Permintaan p) {
        User u;
        if (Main.user.bolehMeminta()) {
            Makanan m = DataStore.cariMakanan(p.getMakananId());
            u = DataStore.cariUser(m.getPenyediaId());
        } else {
            u = DataStore.cariUser(p.getPenerimaId());
        }
        return u == null ? "-" : u.getNamaTampil();
    }
}
