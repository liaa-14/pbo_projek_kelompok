package com.foodrescue.controller;

import com.foodrescue.DataStore;
import com.foodrescue.Main;
import com.foodrescue.model.Makanan;
import com.foodrescue.model.Penyedia;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/** Halaman 3 (Dinata): Form input dan edit makanan berlebih. */
public class InputMakananController {

    private static final int MAKS_DESKRIPSI = 250;

    @FXML private TextField txtNama, txtJumlah, txtJam, txtLokasi;
    @FXML private ComboBox<String> cbSatuan;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea txtDeskripsi;
    @FXML private Label lblError, lblJudul;
    @FXML private Button btnSimpan;

    private Makanan diedit; // null berarti mode tambah baru

    @FXML
    private void initialize() {
        cbSatuan.getItems().addAll("porsi", "kotak", "bungkus", "buah", "kg", "liter");
        diedit = Main.makananEdit;
        Main.makananEdit = null; // supaya mode edit tidak terbawa
        btnSimpan.setDisable(!(Main.user instanceof Penyedia));
        if (diedit != null) {
            lblJudul.setText("Edit Makanan");
            btnSimpan.setText("Simpan Perubahan");
        }
        isiForm();
    }

    /** Mode tambah: nilai awal. Mode edit: nilai makanan yang dipilih. */
    private void isiForm() {
        if (diedit == null) {
            txtNama.clear();
            txtJumlah.setText("1");
            cbSatuan.getSelectionModel().selectFirst();
            dpTanggal.setValue(LocalDate.now());
            txtJam.setText("20:00");
            txtLokasi.clear();
            txtDeskripsi.clear();
        } else {
            LocalDateTime batas = diedit.getWaktuBatas();
            txtNama.setText(diedit.getNama());
            txtJumlah.setText(String.valueOf(diedit.getJumlah()));
            cbSatuan.setValue(diedit.getSatuan());
            dpTanggal.setValue(batas.toLocalDate());
            txtJam.setText(batas.format(DateTimeFormatter.ofPattern("HH:mm")));
            txtLokasi.setText(diedit.getLokasi());
            txtDeskripsi.setText(diedit.getDeskripsi());
        }
        lblError.setText("");
    }

    @FXML
    private void onReset() {
        isiForm();
    }

    @FXML
    private void onSimpan() {
        try {
            String nama = txtNama.getText().trim();
            String lokasi = txtLokasi.getText().trim();
            String deskripsi = txtDeskripsi.getText().trim();

            if (nama.isEmpty() || lokasi.isEmpty()) {
                lblError.setText("Nama makanan dan lokasi wajib diisi.");
                return;
            }
            if (deskripsi.length() > MAKS_DESKRIPSI) {
                lblError.setText("Deskripsi maksimal " + MAKS_DESKRIPSI + " karakter.");
                return;
            }

            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) {
                lblError.setText("Jumlah harus lebih dari 0.");
                return;
            }
            if (dpTanggal.getValue() == null) {
                lblError.setText("Tanggal batas konsumsi wajib diisi.");
                return;
            }

            LocalTime jam = LocalTime.parse(txtJam.getText().trim(),
                    DateTimeFormatter.ofPattern("H:mm"));
            LocalDateTime waktu = LocalDateTime.of(dpTanggal.getValue(), jam);
            if (!waktu.isAfter(LocalDateTime.now())) {
                lblError.setText("Batas konsumsi harus setelah waktu sekarang.");
                return;
            }

            String batas = waktu.format(Makanan.FORMAT_BATAS);
            String satuan = cbSatuan.getValue();

            if (diedit == null) {
                DataStore.tambahMakanan(new Makanan(0, Main.user.getId(), nama, jumlah,
                        satuan, batas, lokasi, deskripsi, Makanan.TERSEDIA));
                Main.info("Makanan '" + nama + "' berhasil ditambahkan.");
            } else {
                // satuan tidak boleh berubah jika sudah ada permintaan (statistik)
                boolean adaPermintaan = DataStore.getPermintaan().stream()
                        .anyMatch(p -> p.getMakananId() == diedit.getId());
                if (adaPermintaan && !satuan.equals(diedit.getSatuan())) {
                    lblError.setText("Satuan tidak bisa diubah karena sudah ada permintaan.");
                    return;
                }
                diedit.perbarui(nama, jumlah, satuan, batas, lokasi, deskripsi);
                DataStore.simpanMakanan();
                Main.info("Makanan '" + nama + "' berhasil diperbarui.");
            }
            Main.goTo("kelola_makanan");
        } catch (NumberFormatException e) {
            lblError.setText("Jumlah harus berupa angka.");
        } catch (DateTimeParseException e) {
            lblError.setText("Format jam salah. Contoh: 20:30");
        }
    }
}