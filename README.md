# Aplikasi Pemesanan Juice Bar Implementasi Java Swing, MySQL & Thread

Latihan / Case Study Pemrograman Berorientasi Objek (PBO) **Thread dan Database pada Java**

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
### 1. Setup Project & Referenced Libraries (Ketentuan 1)
File `mysql-connector-j-26.10.0.jar` sudah disalin ke folder `lib/` dan diimport ke **Referenced Libraries** pada panel **Java Projects** di VS Code.
<img width="598" height="395" alt="Screenshot (1960)" src="https://github.com/user-attachments/assets/d3b520c5-ba05-464c-924e-72ac34a7a7be" />



---

### 2. Create + Thread & GUI: Disable Button & `Status: Saving...` (Ketentuan 2, 3 & 4)
Saat pesanan **Alya** (`Fresh Orange`, `2` gelas) dikirim dengan tombol **Tambah**, seluruh tombol otomatis dinonaktifkan (*disabled*) dan label status pojok kiri bawah menampilkan **`Status: Saving...`** selama query dijalankan di background `Thread`.
<img width="1042" height="715" alt="Screenshot (1950)" src="https://github.com/user-attachments/assets/68f43ace-9f6e-454f-a638-77282f055129" />



Setelah proses simpan selesai, `SwingUtilities.invokeLater(...)` memperbarui tabel. Verifikasi di MariaDB (`SELECT * FROM pesanan;`) membuktikan data masuk ke database:
<img width="892" height="240" alt="Screenshot (195<img width="1042" height="693" alt="Screenshot (1952)" src="https://github.com/user-attachments/assets/b1d3c7c5-83f3-4e9c-8d11-324eec585a0f" />
<img width="1042" height="693" alt="Screenshot (1952)" src="https://github.com/user-attachments/assets/4f376d23-f8aa-4126-9c84-dde158adfdee" />
1)" src="https://github.com/user-attachments/assets/c457e165-1ad0-4be6-81b9-775c4729aefc" />



---

### 3. Update Data (Ketentuan 2 & 3)
Baris **ID #2** (`Ryo`) dipilih pada tabel sehingga form terisi otomatis, lalu nama pemesan diubah menjadi **`Hihu`** dan tombol **Update** diklik.
<img width="1042" height="693" alt="Screenshot (1952)" src="https://github.com/user-attachments/assets/43bf4594-1454-4f1f-bcd2-5f8a40dd20f6" />


Tabel pada GUI diperbarui (`Status: Updated!`, `Total Menunggu: Rp 114.000`):
<img width="1042" height="694" alt="Screenshot (1953)" src="https://github.com/user-attachments/assets/14713b54-417e-43f9-942d-a78485b2ee4e" />



Verifikasi perubahan pada database MariaDB/MySQL (`ID #2` berubah menjadi `Hihu`):
<img width="907" height="227" alt="Screenshot (1954)" src="https://github.com/user-attachments/assets/52686fe7-8554-4d00-beea-c5a48354f8e4" />



---

### 4. Tambah Data ID #3 & Delete Data (Ketentuan 2 & 3)
Pesanan baru **ID #3** (`Joy`, `Mango Sunset`, `4` gelas) berhasil ditambahkan (`Status: Saved! (ID #3)`, `Total Menunggu: Rp 174.000`), kemudian baris **ID #2** (`Hihu`) dipilih untuk dihapus.
<img width="1040" height="705" alt="Screenshot (1955)" src="https://github.com/user-attachments/assets/ce487908-5e10-48d6-8ced-162e3104491d" />



Dialog konfirmasi muncul sebelum transaksi `DELETE` dijalankan:
<img width="1040" height="709" alt="Screenshot (1956)" src="https://github.com/user-attachments/assets/e3447e37-14f1-4c8b-bb1b-45271ec137bd" />



Setelah memilih **Yes**, data **ID #2** terhapus dari tabel (`Status: Deleted!`, `Total Menunggu: Rp 84.000`):
<img width="1034" height="701" alt="Screenshot (1957)" src="https://github.com/user-attachments/assets/af10ad4a-c445-45a5-a251-c1485b8c8cc0" />



Verifikasi akhir di database MariaDB/MySQL (`ID #1 Alya` dan `ID #3 Joy` tersisa):
<img width="1034" height="701" alt="Screenshot (1957)" src="https://github.com/user-attachments/assets/1a0da244-2a02-43db-8966-43ba9de3363c" />


