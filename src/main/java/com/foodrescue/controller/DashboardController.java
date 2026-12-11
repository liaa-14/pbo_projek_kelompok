package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Penyedia;
import com.foodrescue.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.Comparator;
import java.util.List;

/** Halaman 2 (El): Dashboard daftar makanan. */
public class DashboardController {

    @FXML private Label lblJudul, lblSapa, lblKosong;
    @FXML private TextField txtCari;
    @FXML private FlowPane flowCards;

    @FXML
    private void initialize() {
        lblJudul.setText(Main.user.getJudulDashboard());
        String keterangan = Main.user instanceof Penyedia
                ? "Berikut daftar makanan milik Anda."
                : "Berikut makanan berlebih yang bisa diselamatkan.";
        lblSapa.setText("Halo, " + Main.user.getNama() + "! " + keterangan);
        txtCari.textProperty().addListener((o, a, b) -> muatKartu());
        muatKartu();
    }

    private void muatKartu() {
        String kata = txtCari.getText().trim().toLowerCase();
        flowCards.getChildren().clear();
        List<Makanan> daftar = DataStore.getMakanan().stream()
                .filter(this::bolehTampil)
                .filter(m -> m.getNama().toLowerCase().contains(kata))
                .sorted(Comparator.comparing(Makanan::getWaktuBatas))
                .toList();
        for (Makanan m : daftar) {
            flowCards.getChildren().add(buatKartu(m));
        }
        boolean kosong = flowCards.getChildren().isEmpty();
        lblKosong.setVisible(kosong);
        lblKosong.setManaged(kosong);
    }

    /** Penyedia: hanya miliknya. Penerima: hanya yang masih bisa diminta. */
    private boolean bolehTampil(Makanan m) {
        if (Main.user instanceof Penyedia) {
            return m.getPenyediaId() == Main.user.getId();
        }
        return m.bisaDiminta();
    }

    private VBox buatKartu(Makanan m) {
        StackPane gambar = new StackPane(new Label(m.getNama().substring(0, 1).toUpperCase()));
        gambar.getStyleClass().add("food-thumb");
        gambar.getChildren().get(0).getStyleClass().add("food-initial");
        gambar.setPrefHeight(92);

        Label nama = new Label(m.getNama());
        nama.getStyleClass().add("food-title");
        nama.setWrapText(true);

        User penyedia = DataStore.cariUser(m.getPenyediaId());
        Label pemilik = new Label(penyedia == null ? "-" : penyedia.getNamaTampil());
        pemilik.getStyleClass().add("muted");

        Label jumlah = new Label("Jumlah: " + m.getJumlah() + " " + m.getSatuan());
        Label batas = new Label("Batas konsumsi: " + m.getBatas());
        batas.getStyleClass().add("time-left");

        Label status = new Label(m.getStatusTampil());
        status.getStyleClass().addAll("badge", m.bisaDiminta() ? "badge-ok" : "badge-taken");

        Button detail = new Button("Lihat Detail");
        detail.getStyleClass().add("btn-primary");
        detail.setMaxWidth(Double.MAX_VALUE);
        detail.setOnAction(e -> {
            Main.makananDipilih = m;
            Main.goTo("detail_makanan");
        });

        VBox isi = new VBox(6, nama, pemilik, jumlah, batas, status, detail);
        isi.getStyleClass().add("food-body");

        VBox kartu = new VBox(7, gambar, isi);
        kartu.getStyleClass().add("food-card");
        kartu.setPrefWidth(250);
        return kartu;
    }
}