# Character Manager FX v0.8

Aplikasi JavaFX + FXML untuk mengelola karakter. Lanjutan dari v0.7 (tugas kelompok), dikembangkan secara individu pada TP19.

**Nama:** Sola Gratia Hutasoit  
**NIM:** 253303621286

## Teknologi
Java 17, JavaFX 21, Maven

## Cara Menjalankan
    mvn javafx:run

## TP19

### Screenshot
**1. Counter nama aktif**

![Counter nama](docs/tp19/01-counter.png)

**2. Kartu hover**

![Kartu hover](docs/tp19/02-hover.png)

**3. Kartu terpilih dengan status detail**

![Kartu terpilih](docs/tp19/03-terpilih.png)

**4. Filter aktif dengan header "n dari total"**

![Filter aktif](docs/tp19/04-filter.png)

### Fitur Tambahan: Tombol Delete di Keyboard
Kartu yang terpilih bisa dihapus dengan menekan tombol Delete.
- **Event:** KeyEvent (`KeyCode.DELETE`), dipasang pada `cardsBox` dengan `setOnKeyPressed`.
- **View:** `cardsBox` menerima fokus saat kartu diklik.
- **Controller:** memeriksa tombol yang ditekan lalu memanggil `handleDelete()`.
- **Model:** `removeCharacter(String)` menghapus karakter.

### Tabel Uji
| No | Aksi | Hasil diharapkan | Hasil nyata | Konsep event |
|---|---|---|---|---|
| 1 | Buka aplikasi | Simpan dan Hapus nonaktif, counter 0/20 | Sesuai | Keadaan awal |
| 2 | Ketik "Bima" | Counter 4/20, Simpan aktif | Sesuai | ChangeListener |
| 3 | Hapus semua isi nama | Counter 0/20, Simpan nonaktif | Sesuai | ChangeListener |
| 4 | Simpan nama "ab", lalu mengetik lagi | Pesan error muncul lalu hilang | Sesuai | ChangeListener |
| 5 | Tekan Enter saat nama kosong | Pesan "Nama wajib diisi" | Sesuai | ActionEvent |
| 6 | Simpan nama "Bima" | Kartu baru dan pesan "Tersimpan: Bima" | Sesuai | ActionEvent |
| 7 | Tekan Esc di kolom nama | Form kosong | Sesuai | KeyEvent |
| 8 | Klik Reset | Form kosong | Sesuai | ActionEvent |
| 9 | Arahkan dan jauhkan kursor dari kartu | Warna berubah lalu kembali | Sesuai | MouseEvent |
| 10 | Klik kartu | Kartu biru, detail di bar status | Sesuai | MouseEvent |
| 11 | Hover kartu terpilih | Tetap biru | Sesuai | MouseEvent |
| 12 | Klik kartu terpilih lagi | Pilihan batal, Hapus nonaktif | Sesuai | MouseEvent |
| 13 | Klik ganda kartu | Nama tersalin dan fokus pindah, kartu tetap terpilih | Sesuai | getClickCount() |
| 14 | Pilih filter MAGE | Hanya MAGE, header "n dari total" | Sesuai | ActionEvent |
| 15 | Pilih kartu, klik Hapus | Kartu hilang, total berkurang | Sesuai | ActionEvent |
| 16 | (Kasus sendiri) Pilih kartu, tekan Delete | Kartu terhapus | Sesuai | KeyEvent |
| 17 | (Kasus sendiri) Tekan Delete saat mengetik nama | Tidak ada kartu terhapus | Sesuai | Tujuan KeyEvent |

### Regresi v0.7
| Kasus | Hasil (Lulus/Tidak) | Perbaikan |
|---|---|---|
| 1-12 (ModelCheck) | Lulus | - |
| 13 Level diisi teks | Lulus | - |

### Peta Handler
| Event | Node | Cara mendaftar | Method |
|---|---|---|---|
| ActionEvent | nameField (Enter) | FXML onAction | handleSave |
| ActionEvent | saveButton | FXML onAction | handleSave |
| ActionEvent | tombol Reset | FXML onAction | handleReset |
| ActionEvent | deleteButton | FXML onAction | handleDelete |
| ActionEvent | filterCombo | FXML onAction | handleFilter |
| KeyEvent | nameField | FXML onKeyPressed | handleNameKey |
| KeyEvent | cardsBox | setOnKeyPressed | lambda (handleDelete) |
| Perubahan teks | nameField.textProperty() | addListener | lambda ChangeListener |
| MouseEvent | kartu | setOnMouseEntered | lambda (warna hover) |
| MouseEvent | kartu | setOnMouseExited | lambda (warna normal) |
| MouseEvent | kartu | setOnMouseClicked | lambda (pilih, klik ganda) |

### Analisis Event Handling
[Google Docs Bagian D](https://docs.google.com/document/d/1KO8uoGBcCTbB4prghv5BNcvD6ytTy6AYCYQBvR9xITc/edit?usp=sharing)