package com.foodrescue;

import com.foodrescue.controller.MainLayoutController;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;

/** Class utama: menjalankan aplikasi dan mengatur perpindahan halaman. */
public class Main {
    /**
     * Class Application dipisah dari Main supaya Main bisa dijalankan dari classpath
     * (NetBeans / java -cp) tanpa error "JavaFX runtime components are missing".
     */
    public static class App extends Application {
        @Override
        public void start(Stage s) {
            Main.mulai(s);
        }
    }

    private static final String VIEW = "/com/foodrescue/view/";
    private static final String CSS = "/com/foodrescue/css/style.css";

    private static Stage stage;
    private static MainLayoutController layout;

    public static User user;               // user yang sedang login
    public static Makanan makananDipilih;  // makanan yang sedang dilihat
    public static Makanan makananEdit; // makanan yang akan diedit (null = tambah baru)

    private static void mulai(Stage s) {
        stage = s;
        stage.setTitle("FoodRescue - Penyelamatan Makanan Berlebih");
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        showLogin();
        stage.show();
    }

    private static FXMLLoader loader(String nama) {
        return new FXMLLoader(Main.class.getResource(VIEW + nama + ".fxml"));
    }

    private static Parent muat(String nama) {
        try {
            return loader(nama).load();
        } catch (IOException e) {
            throw new RuntimeException("Gagal memuat halaman " + nama, e);
        }
    }

    private static void ganti(Parent root) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 1180, 740);
            scene.getStylesheets().add(Main.class.getResource(CSS).toExternalForm());
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
    }

    /** Halaman Login / Register. */
    public static void showLogin() {
        user = null;
        ganti(muat("login"));
    }

    /** Kerangka utama (sidebar) lalu buka dashboard. */
    public static void showMain() {
        try {
            FXMLLoader l = loader("main_layout");
            Parent root = l.load();
            layout = l.getController();
            ganti(root);
            goTo("dashboard");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** Ganti isi halaman, mis. goTo("riwayat"). */
    public static void goTo(String halaman) {
        layout.setContent(muat(halaman), halaman);
    }

    // ---------- dialog ----------
    private static Alert buatAlert(Alert.AlertType tipe, String pesan) {
        Alert a = new Alert(tipe, pesan);
        a.setTitle("FoodRescue");
        a.setHeaderText(null);
        a.getDialogPane().getStylesheets().add(Main.class.getResource(CSS).toExternalForm());
        a.getDialogPane().getStyleClass().add("dialog-green");
        return a;
    }

    public static void info(String pesan) {
        buatAlert(Alert.AlertType.INFORMATION, pesan).showAndWait();
    }

    public static void error(String pesan) {
        buatAlert(Alert.AlertType.ERROR, pesan).showAndWait();
    }

    public static boolean konfirmasi(String pesan) {
        return buatAlert(Alert.AlertType.CONFIRMATION, pesan).showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
