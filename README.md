# Aplikasi Pemesanan Juice Bar (Java Swing, MySQL & Thread)

Latihan / Case Study Pemrograman Berorientasi Objek (PBO) — **Thread dan Database pada Java**

- **Nama:** Alya Zulfadila
- **NIM:** F1D02510102

---

## Pemenuhan Ketentuan Tugas

| No | Ketentuan | Implementasi | Bukti Screenshot |
| :--- | :--- | :--- | :--- |
| 1 | **Database & SQL Connector `.jar`** | Menggunakan MySQL/MariaDB (`db_juicebar`, tabel `pesanan`) dengan `mysql-connector-j-26.10.0.jar` di folder `lib/` yang telah diimport ke **JAVA PROJECTS → Referenced Libraries** di VS Code. | `Screenshot (1960).png` |
| 2 | **CRUD pada DAO** | Diimplementasikan pada `PesananDAO.java` menggunakan `Connection`, `PreparedStatement` (termasuk `RETURN_GENERATED_KEYS`), **transaction** (`setAutoCommit(false)`, `commit()`, `rollback()`), dan `ResultSet`. | `Screenshot (1950)–(1958).png` |
| 3 | **Pattern `DB on a thread → invokeLater → UI`** | Seluruh operasi database pada `Main.java` dijalankan di background `new Thread(...)`, lalu pembaruan `JTable`, label total, dan status dikembalikan ke Event Dispatch Thread (EDT) lewat `SwingUtilities.invokeLater(...)`. | `Screenshot (1950), (1953), (1957).png` |
| 4 | **GUI & Thread Click Handler** | Saat tombol diklik (`Tambah`, `Update`, `Hapus`, `Konfirmasi Pesan`, `Refresh`), seluruh tombol dinonaktifkan sementara (`setBusy(true, ...)`) dan label status menampilkan **`Saving...`** / `Updating...` / `Deleting...` / `Processing...` / `Loading...` hingga proses selesai. | `Screenshot (1950).png` |

---

## Struktur Project

```text
Gui yg bnr/
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── src/
│   ├── Koneksi.java      # Koneksi JDBC ke database db_juicebar
│   ├── Pesanan.java      # Model data pesanan
│   ├── PesananDAO.java   # DAO CRUD (PreparedStatement, transaction, ResultSet)
│   └── Main.java         # OOP (Aksi, DataJuice, JuiceBar) + Swing GUI + Thread
└── README.md
```

### Struktur Database (`db_juicebar`)
```sql
CREATE DATABASE IF NOT EXISTS db_juicebar;
USE db_juicebar;

CREATE TABLE IF NOT EXISTS pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pemesan VARCHAR(100) NOT NULL,
    menu VARCHAR(50) NOT NULL,
    jumlah INT NOT NULL,
    subtotal INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Menunggu'
);
```

---

## Cara Menjalankan

1. Pastikan **MySQL di XAMPP** menyala (**Start** / hijau) dan tabel `pesanan` sudah dibuat di `db_juicebar`.
2. Buka folder project di **VS Code** dan pastikan `mysql-connector-j-26.10.0.jar` sudah terdaftar di **Java Projects → Referenced Libraries**.
3. Buka `src/Main.java`, lalu tekan **`F5`** *(atau jalankan lewat terminal)*:
   ```powershell
   javac -cp "lib\mysql-connector-j-26.10.0.jar" src\*.java
   java -cp ".;lib\mysql-connector-j-26.10.0.jar" src.Main
   ```

---

## Dokumentasi & Bukti Pengujian

> *Catatan:* Simpan seluruh file `Screenshot (1950).png` sampai `Screenshot (1960).png` satu folder dengan `README.md` agar semua gambar tampil otomatis di VS Code Markdown Preview maupun GitHub.

### 1. Setup Project & Referenced Libraries (Ketentuan 1)
File `mysql-connector-j-26.10.0.jar` sudah disalin ke folder `lib/` dan diimport ke **Referenced Libraries** pada panel **Java Projects** di VS Code.



---

### 2. Create + Thread & GUI: Disable Button & `Status: Saving...` (Ketentuan 2, 3 & 4)
Saat pesanan **Ryo** (`Berry Breeze`, `5` gelas) dikirim dengan tombol **Tambah**, seluruh tombol otomatis dinonaktifkan (*disabled*) dan label status pojok kiri bawah menampilkan **`Status: Saving...`** selama query dijalankan di background `Thread`.



Setelah proses simpan selesai, `SwingUtilities.invokeLater(...)` memperbarui tabel. Verifikasi di MariaDB (`SELECT * FROM pesanan;`) membuktikan data masuk ke database:



---

### 3. Update Data (Ketentuan 2 & 3)
Baris **ID #2** (`Ryo`) dipilih pada tabel sehingga form terisi otomatis, lalu nama pemesan diubah menjadi **`Hihu`** dan tombol **Update** diklik.



Tabel pada GUI diperbarui (`Status: Updated!`, `Total Menunggu: Rp 114.000`):



Verifikasi perubahan pada database MariaDB/MySQL (`ID #2` berubah menjadi `Hihu`):



---

### 4. Tambah Data ID #3 & Delete Data (Ketentuan 2 & 3)
Pesanan baru **ID #3** (`Joy`, `Mango Sunset`, `4` gelas) berhasil ditambahkan (`Status: Saved! (ID #3)`, `Total Menunggu: Rp 174.000`), kemudian baris **ID #2** (`Hihu`) dipilih untuk dihapus.



Dialog konfirmasi muncul sebelum transaksi `DELETE` dijalankan:



Setelah memilih **Yes**, data **ID #2** terhapus dari tabel (`Status: Deleted!`, `Total Menunggu: Rp 84.000`):



Verifikasi akhir di database MariaDB/MySQL (`ID #1 Alya` dan `ID #3 Joy` tersisa):


