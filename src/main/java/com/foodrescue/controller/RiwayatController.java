package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Permintaan;
import com.foodrescue.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Halaman 7 (Lia): Riwayat donasi (penyedia) / pengambilan (penerima). */
public class RiwayatController {

    @FXML private Label lblJudul;
    @FXML private ComboBox<String> cbFilter;
    @FXML private TableView<Permintaan> tblRiwayat;
    @FXML private TableColumn<Permintaan, String> colTanggal, colMakanan, colPihak, colJumlah, colStatus;

    @FXML
    private void initialize() {
        lblJudul.setText(Main.user.getJudulRiwayat());
        colPihak.setText(Main.user.bolehMeminta() ? "Penyedia" : "Penerima");
        tblRiwayat.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblRiwayat.setPlaceholder(new Label("Belum ada riwayat."));

        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTanggal()));
        colMakanan.setCellValueFactory(c -> {
            Makanan m = DataStore.cariMakanan(c.getValue().getMakananId());
            return new SimpleStringProperty(m == null ? "-" : m.getNama());
        });
        colPihak.setCellValueFactory(c -> new SimpleStringProperty(namaPihak(c.getValue())));
        colJumlah.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getJumlah())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        warnaiStatus();

        cbFilter.getItems().addAll("Semua", Permintaan.MENUNGGU,
                Permintaan.DISETUJUI, Permintaan.DITOLAK);
        cbFilter.setValue("Semua");
        cbFilter.valueProperty().addListener((o, lama, baru) -> muat());

        muat();
    }

    private void muat() {
        String filter = cbFilter.getValue();
        tblRiwayat.setItems(FXCollections.observableArrayList(
                DataStore.permintaanUntuk(Main.user).stream()
                        .filter(p -> filter.equals("Semua") || p.getStatus().equals(filter))
                        .sorted((a, b) -> b.getId() - a.getId()).toList()));
    }

    /** CellFactory: oranye = Menunggu, hijau = Disetujui, merah = Ditolak. */
    private void warnaiStatus() {
        colStatus.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean kosong) {
                super.updateItem(status, kosong);
                if (kosong || status == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                String warna = switch (status) {
                    case Permintaan.MENUNGGU -> "#E65100";
                    case Permintaan.DISETUJUI -> "#2E7D32";
                    default -> "#C62828";
                };
                setText(status);
                setStyle("-fx-text-fill: " + warna + "; -fx-font-weight: bold;");
            }
        });
    }

    /** Penerima melihat nama penyedia; penyedia melihat nama penerima. */
    private String namaPihak(Permintaan p) {
        User u;
        if (Main.user.bolehMeminta()) {
            Makanan m = DataStore.cariMakanan(p.getMakananId());
            u = m == null ? null : DataStore.cariUser(m.getPenyediaId());
        } else {
            u = DataStore.cariUser(p.getPenerimaId());
        }
        return u == null ? "-" : u.getNamaTampil();
    }
}