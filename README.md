# FoodRescue (versi sederhana)

Aplikasi JavaFX (FXML + CSS hijau-putih), database CSV di folder `data/`.

## Menjalankan
Butuh JDK 17+ dan Maven. Dari folder proyek: `mvn clean javafx:run`
(atau klik `run.bat` di Windows / `./run.sh` di Linux & Mac). Jalankan dari folder proyek agar folder `data/` terbaca.

Akun demo (kata sandi 123456): sari@demo.com, roti@demo.com (penyedia); rina@demo.com, panti@demo.com (penerima).

## Pembagian halaman
| Anggota | Halaman |
|---|---|
| El | Login/Register (login.fxml), Dashboard (dashboard.fxml) |
| Dinata | Input Makanan (input_makanan.fxml), Kelola Makanan (kelola_makanan.fxml) |
| Odi | Detail Makanan (detail_makanan.fxml), Form Permintaan (permintaan.fxml) |
| Lia | Riwayat (riwayat.fxml), Profil & Statistik (profil.fxml) |

Tiap FXML punya controller dengan nama serupa di `controller/`.

## 4 Pilar OOP (letaknya)
1. Encapsulation: atribut `private` + getter/setter di `User`, `Makanan`, `Permintaan` (mis. `Makanan.setJumlah()` ada validasi).
2. Inheritance: `Penyedia` dan `Penerima` mewarisi `User` (`extends User`).
3. Polymorphism: method `getJudulDashboard()`, `getJudulRiwayat()`, `terkait()`, `bolehMeminta()`, `getNamaTampil()` di-override berbeda di `Penyedia` dan `Penerima`. Dipanggil lewat satu tipe `User` (mis. `Main.user.getJudulDashboard()`).
4. Abstraction: `User` adalah `abstract class` dengan method abstract.

## Struktur
```
Main.java        -> start aplikasi + pindah halaman + dialog
DataStore.java   -> baca/tulis CSV (users, makanan, permintaan)
model/           -> User (abstract), Penyedia, Penerima, Makanan, Permintaan
controller/      -> 1 controller per halaman + MainLayoutController (sidebar)
resources/       -> view/*.fxml dan css/style.css
```
Catatan: data teks disimpan tanpa koma (koma otomatis diganti spasi) supaya CSV tetap sederhana.
