# Penjualan 2410010208

Aplikasi desktop **Java Swing** untuk mengelola data toko online: admin, owner, pelanggan, produk, keranjang belanja, pemesanan beserta detailnya, pembayaran, dan invoice. Semua data disimpan di database **MySQL**.

| Nama | NPM |
|---|---|
| Akhmad Saubari | 2410010208 |

Aplikasi ini adalah kumpulan **form CRUD** (Create, Read, Update, Delete). Setiap form mewakili satu tabel di database. Lewat form itu pengguna bisa menambah, melihat, mengubah, dan menghapus data.

---

## Daftar Isi

1. [Fitur](#fitur)
2. [Desain Sistem](#desain-sistem)
   - [Entity Relationship Diagram (ERD)](#entity-relationship-diagram-erd)
   - [Use Case Diagram](#use-case-diagram)
3. [Teknologi](#teknologi)
4. [Struktur Proyek](#struktur-proyek)
5. [Cara Menjalankan](#cara-menjalankan)
6. [Cara Kerja](#cara-kerja)
7. [Nilai yang Harus Diketik Persis](#nilai-yang-harus-diketik-persis)
8. [Menambah Form Baru](#menambah-form-baru)
9. [Catatan dan Keterbatasan](#catatan-dan-keterbatasan)
10. [Pembuat](#pembuat)
11. [Lisensi](#lisensi)

---

## Fitur

Halaman utama berisi 9 tombol. Setiap tombol membuka form untuk satu tabel:

| Form | Tabel database | Isi data |
|---|---|---|
| Form Admin | `admin` | Admin toko: nama, email, username, password |
| Form Owner | `owner` | Pemilik toko: nama, email, username, password |
| Form Pelanggan | `pelanggan` | Pelanggan: nama, alamat, no. telepon, email, username, password |
| Form Produk | `produk` | Produk yang dijual: admin pengelola, nama, harga, stok, gambar, deskripsi |
| Form Keranjang | `keranjang` | Produk yang masih ada di keranjang pelanggan beserta jumlahnya |
| Form Pemesanan | `pemesanan` | Pesanan pelanggan: tanggal, alamat kirim, status |
| Form Detail Pemesanan | `detail_pemesanan` | Produk di dalam satu pesanan: qty, harga satuan, subtotal |
| Form Pembayaran | `pembayaran` | Pembayaran satu pesanan: metode, jumlah, bukti, status |
| Form Invoice | `invoice` | Invoice untuk satu pembayaran: nomor invoice, kode bayar, tanggal |

---

## Desain Sistem

### Entity Relationship Diagram (ERD)

![ERD Database penjualan_2410010208](erd_penjualan.png)

Database `penjualan_2410010208` berisi 9 tabel yang dibagi menjadi dua kelompok:

- **Pengguna**: `admin`, `owner`, `pelanggan`
- **Transaksi**: `produk`, `keranjang`, `pemesanan`, `detail_pemesanan`, `pembayaran`, `invoice`

Hubungan antar tabel:

| Relasi | Jenis | Keterangan |
|---|---|---|
| `admin` → `produk` | nol/satu ke banyak | Satu admin mengelola banyak produk. `id_admin` boleh kosong; jika admin dihapus, nilainya menjadi `NULL`. |
| `pelanggan` → `keranjang` | satu ke banyak | Satu pelanggan bisa menyimpan banyak produk di keranjang. |
| `produk` → `keranjang` | satu ke banyak | Satu produk bisa ada di keranjang banyak pelanggan. |
| `pelanggan` → `pemesanan` | satu ke banyak | Satu pelanggan bisa membuat banyak pesanan. |
| `pemesanan` → `detail_pemesanan` | satu ke banyak | Satu pesanan berisi banyak produk. Jika pesanan dihapus, detailnya ikut terhapus. |
| `produk` → `detail_pemesanan` | satu ke banyak | Satu produk bisa dipesan di banyak pesanan. |
| `pemesanan` → `pembayaran` | satu ke nol/satu | Satu pesanan punya paling banyak satu pembayaran. |
| `pembayaran` → `invoice` | satu ke nol/satu | Satu pembayaran punya paling banyak satu invoice. |

Hal khusus pada struktur tabel:

- `keranjang` tidak punya kolom ID sendiri. Kuncinya gabungan `id_pelanggan` + `id_produk`.
- `detail_pemesanan.subtotal` dihitung otomatis oleh database (`qty * harga_satuan`).
- `owner` tidak berelasi dengan tabel lain.

### Use Case Diagram

![Use Case Diagram Sistem Penjualan 2410010208](usecase_penjualan.png)

Ada tiga aktor, sesuai tiga tabel pengguna di database:

| Aktor | Use case |
|---|---|
| **Pelanggan** | Registrasi akun, login, lihat produk, kelola keranjang, buat pemesanan, lihat status pesanan, lakukan pembayaran (dan upload bukti pembayaran), lihat invoice |
| **Admin** | Login, kelola data produk, kelola data pelanggan, kelola data pemesanan (termasuk detail pemesanan dan ubah status pesanan), verifikasi pembayaran, terbitkan invoice |
| **Owner** | Login, kelola data admin, kelola data owner, lihat laporan penjualan |

> **Catatan:** use case diagram menggambarkan sistem penjualan secara utuh berdasarkan database. Aplikasi desktop ini baru mencakup bagian **kelola data** (form CRUD untuk 9 tabel) dan belum punya fitur login maupun pembagian hak akses per aktor.

---

## Teknologi

- **Java 25** (memakai `record`, `switch` expression, dan *pattern matching* `instanceof`)
- **Java Swing** untuk tampilan, dengan tema Nimbus
- **MySQL** dan driver `mysql-connector-java` 8.0.33
- **Maven** untuk build
- **PlantUML** untuk ERD dan use case diagram

---

## Struktur Proyek

```
penjualan_2410010208/
├── pom.xml                         # Konfigurasi Maven
├── dummy_data.sql                  # Data contoh untuk mengisi database
├── erd_penjualan.png               # Gambar ERD
├── usecase_penjualan.png           # Gambar use case diagram
└── src/main/java/
    ├── praktekpbo2_saubari/
    │   └── Praktekpbo2_Saubari.java   # Titik masuk program (main)
    ├── crud/
    │   └── Crud.java                  # Koneksi database dan semua query SQL
    └── frame/
        ├── FrameUtama.java            # Halaman utama (menu tombol)
        ├── FrameTabel.java            # Kerangka umum semua form CRUD
        ├── Kolom.java                 # Definisi satu isian form
        ├── SkalaFont.java             # Ukuran tulisan ikut ukuran jendela
        └── Frame*.java                # 9 form, satu untuk setiap tabel
```

---

## Cara Menjalankan

### Prasyarat

- JDK 25
- Maven
- Server MySQL di `localhost:3306` dengan database `penjualan_2410010208`

### Langkah-langkah

1. **Atur koneksi** jika perlu, di `src/main/java/crud/Crud.java`:
   ```java
   private String username = "sherifl";
   private String password = "asdf";
   private String urlDatabase = "jdbc:mysql://localhost:3306/penjualan_2410010208";
   ```

2. **(Opsional) Isi data contoh:**
   ```bash
   mysql -u <username> -p penjualan_2410010208 < dummy_data.sql
   ```
   Semua ID data contoh dimulai dari 101.

3. **Jalankan aplikasi:**
   ```bash
   mvn compile exec:java
   ```
   Atau buat file JAR terlebih dahulu:
   ```bash
   mvn package
   java -cp target/Penjualan_2410010208-1.0-SNAPSHOT.jar:<path-ke-mysql-connector.jar> praktekpbo2_saubari.Praktekpbo2_Saubari
   ```
   (JAR hasil `mvn package` tidak memuat driver MySQL, jadi driver perlu ditambahkan ke classpath.)

Setiap form juga punya `main()` sendiri, jadi satu form bisa dijalankan langsung untuk pengujian, misalnya `FrameProduk`.

---

## Cara Kerja

### 1. Program dimulai

`Praktekpbo2_Saubari.main()` memanggil `FrameUtama.main()`. Fungsi ini memasang tema Nimbus lalu menampilkan **Halaman Utama**.

### 2. Halaman Utama (`FrameUtama`)

Daftar menu disimpan dalam array `DAFTAR_MENU`. Tombol disusun dua kolom. Saat tombol diklik, form dibuka dengan ukuran dan posisi yang sama dengan halaman utama, termasuk saat layar penuh.

### 3. Satu kerangka untuk semua form (`FrameTabel`)

Kesembilan form mewarisi kelas abstrak `FrameTabel`. Setiap form cukup menyebutkan judul, nama tabel, kolom kunci, dan daftar kolom (`Kolom`).

`FrameTabel` punya dua cara pakai:

**a. Tabel dengan satu ID `AUTO_INCREMENT`** (8 tabel). Contoh `FrameAdmin.java`:

```java
super("Frame Admin", "admin", "id_admin", "Id Admin",
    new Kolom("nama_admin", "Nama Admin", true),
    new Kolom("email_admin", "Email", true),
    new Kolom("username_admin", "Username", true),
    new Kolom("password_admin", "Password", true));
```

**b. Tabel dengan kunci gabungan** (hanya `keranjang`, kuncinya `id_pelanggan` + `id_produk`). Kolom kunci ditandai dengan `Kolom.kunci(...)`:

```java
super("Frame Keranjang", "keranjang",
    Kolom.kunci("id_pelanggan", "Id Pelanggan"),
    Kolom.kunci("id_produk", "Id Produk"),
    new Kolom("qty", "Qty", false, "Kosongkan = 1"));
```

Jenis isian lainnya:

- `new Kolom(nama, label, wajib, petunjuk)` → petunjuk muncul sebagai *tooltip* saat kursor diarahkan ke kotak isian (misalnya daftar pilihan status).
- `Kolom.hitung(nama, label)` → kolom yang dihitung database (`subtotal` di `detail_pemesanan`). Kolom ini hanya ditampilkan dan tidak bisa diketik.

Dari data itu, `FrameTabel` membuat tampilan secara otomatis:

1. Judul di bagian atas.
2. Satu baris label dan kotak isian untuk setiap kolom. Kolom wajib diberi tanda `*`. Kolom yang namanya diawali `password` memakai kotak sandi (`JPasswordField`).
3. Tombol **SIMPAN**, **UBAH**, dan **HAPUS**.
4. Tabel berisi semua data di bagian bawah.

### 4. Alur penggunaan form

| Aksi | Yang terjadi |
|---|---|
| **Membuka form** | Semua data tabel diambil dan ditampilkan, diurutkan berdasarkan kunci. Kolom password ditampilkan sebagai `****`. |
| **Klik baris tabel** | Data baris itu dimuat ke kotak isian. |
| **Mengetik ID** | Jika semua kunci sudah berupa angka dan datanya ada, isian langsung terisi otomatis. |
| **SIMPAN** | Memeriksa kunci dan isian wajib. Jika ID dikosongkan, database membuat ID otomatis. Jika kunci sudah ada, data ditolak. Setelah berhasil, form dikosongkan dan tabel dimuat ulang. |
| **UBAH** | Kunci wajib diisi. Data dengan kunci itu diperbarui. |
| **HAPUS** | Kunci wajib diisi. Ada konfirmasi "Yakin hapus?" sebelum data dihapus. |

### 5. Lapisan database (`Crud`)

Kelas `Crud` menangani koneksi ke MySQL dan menyusun query SQL dari nama tabel dan kolom yang diberikan form. Semua method menerima **array kunci**, jadi bisa dipakai untuk kunci tunggal maupun kunci gabungan:

- `simpanData()` → `INSERT INTO ...`
- `ubahData()` → `UPDATE ... SET ... WHERE kunci1 = ? AND kunci2 = ?`
- `hapusData()` → `DELETE FROM ... WHERE ...`
- `cariData()` → mengambil satu baris berdasarkan kunci
- `tampilData()` → mengambil semua baris untuk ditampilkan di `JTable`

Nilai isian dikirim dengan `PreparedStatement`, jadi aman dari SQL injection.

**Isian kosong memakai nilai `DEFAULT` dari database.** Contohnya: tanggal pesanan kosong diisi waktu sekarang, status pesanan kosong menjadi `menunggu_pembayaran`, stok produk kosong menjadi `0`, qty keranjang kosong menjadi `1`, dan kolom lain yang boleh kosong menjadi `NULL`.

Pesan kesalahan MySQL diubah menjadi pesan yang mudah dipahami:

| Kode error MySQL | Pesan yang ditampilkan |
|---|---|
| 1062 | Data sudah ada (nilai harus unik) |
| 1452 | ID yang diisi tidak ada di tabel lain (foreign key tidak valid) |
| 1451 | Data tidak bisa dihapus karena masih dipakai tabel lain |
| 1048 | Ada isian wajib yang tidak boleh kosong |
| 1265, 1366 | Isian tidak sesuai jenis data atau pilihan yang tersedia |
| 1292 | Format tanggal salah |
| 3819 | Nilai tidak memenuhi aturan (harga/qty negatif atau nol) |

### 6. Tulisan ikut membesar (`SkalaFont`)

Saat jendela diperbesar, `SkalaFont` memperbesar semua tulisan dan tinggi baris tabel sesuai ukuran jendela, sampai maksimal 1,8 kali ukuran awal. Ukuran awal jendela menjadi ukuran terkecil.

---

## Nilai yang Harus Diketik Persis

Beberapa kolom berjenis `ENUM`, jadi isinya harus salah satu dari pilihan berikut. Pilihan ini juga muncul sebagai *tooltip* di form.

| Kolom | Pilihan |
|---|---|
| `pemesanan.status_pesanan` | `menunggu_pembayaran`, `diproses`, `dikirim`, `selesai`, `dibatalkan` |
| `pembayaran.metode_pembayaran` | `transfer_bank`, `e_wallet`, `cod` |
| `pembayaran.status_pembayaran` | `menunggu_verifikasi`, `lunas`, `ditolak` |

Format tanggal: `yyyy-mm-dd hh:mm:ss`, misalnya `2026-12-06 14:30:00`.

---

## Menambah Form Baru

1. Buat kelas baru, misalnya `FrameKategori.java`:
   ```java
   package frame;

   public class FrameKategori extends FrameTabel {
       public FrameKategori() {
           super("Frame Kategori", "kategori", "id_kategori", "Id Kategori",
               new Kolom("nama_kategori", "Nama Kategori", true));
       }

       public static void main(String args[]) {
           tampilkan(FrameKategori::new);
       }
   }
   ```
2. Tambahkan menunya di `DAFTAR_MENU` dalam `FrameUtama.java`:
   ```java
   new Menu("Form Kategori", FrameKategori::new),
   ```

---

## Catatan dan Keterbatasan

- Username dan password database ditulis langsung di kode (`Crud.java`).
- Password admin, owner, dan pelanggan disimpan sebagai teks biasa, tanpa hash.
- Belum ada fitur login dan pembagian hak akses seperti di use case diagram.
- Kolom yang berhubungan dengan tabel lain (misalnya `Id Pelanggan`) diisi dengan mengetik angka ID, bukan memilih dari daftar.
- Di Form Keranjang, kunci (`Id Pelanggan` dan `Id Produk`) tidak bisa diubah lewat UBAH. Hapus data lalu simpan ulang dengan kunci baru.
- Jika tanggal dikosongkan saat UBAH, tanggal diganti dengan waktu sekarang (nilai `DEFAULT` kolom).

---

## Pembuat

**Akhmad Saubari**, NPM **2410010208**

---

## Lisensi

Proyek ini memakai [Lisensi MIT](LICENSE). Hak cipta © 2026 Akhmad Saubari.
