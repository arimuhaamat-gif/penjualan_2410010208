package crud;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Crud {
    private String username = "sherifl";
    private String password = "asdf";
    private String urlDatabase = "jdbc:mysql://localhost:3306/penjualan_2410010208";
    public Connection koneksidb;

    public Crud() {
        try {
            Driver driverku = new com.mysql.cj.jdbc.Driver();
            DriverManager.registerDriver(driverku);
            this.koneksidb = DriverManager.getConnection(urlDatabase, username, password);
            System.out.println("database penjualan terkoneksi");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    private static boolean kosong(String nilai) {
        return nilai == null || nilai.isBlank();
    }

    // isian kosong memakai nilai DEFAULT kolom di database (NULL, 0, CURRENT_TIMESTAMP, dll)
    private static String tanda(String nilai) {
        return kosong(nilai) ? "DEFAULT" : "?";
    }

    // hanya isian yang tidak kosong yang dikirim sebagai parameter, urut sesuai tanda "?"
    private static int isiParameter(PreparedStatement perintah, int mulai, String[] nilai) throws SQLException {
        int posisi = mulai;
        for (String n : nilai) {
            if (!kosong(n)) {
                perintah.setString(posisi++, n.trim());
            }
        }
        return posisi;
    }

    private static String syaratKunci(String[] kunci) {
        StringBuilder where = new StringBuilder();
        for (int i = 0; i < kunci.length; i++) {
            where.append(i == 0 ? "" : " AND ").append(kunci[i]).append("=?");
        }
        return where.toString();
    }

    private static void isiKunci(PreparedStatement perintah, int mulai, String[] nilaiKunci) throws SQLException {
        for (int i = 0; i < nilaiKunci.length; i++) {
            perintah.setString(mulai + i, nilaiKunci[i].trim());
        }
    }

    private static String teksKunci(String[] kunci, String[] nilaiKunci) {
        StringBuilder teks = new StringBuilder();
        for (int i = 0; i < kunci.length; i++) {
            teks.append(i == 0 ? "" : ", ").append(kunci[i]).append(" ").append(nilaiKunci[i]);
        }
        return teks.toString();
    }

    private void tampilKesalahan(Exception e) {
        int kode = e instanceof SQLException sql ? sql.getErrorCode() : 0;
        String pesan = switch (kode) {
            case 1062 -> "Data sudah ada (nilai harus unik).";
            case 1452 -> "ID yang diisi tidak ada di tabel lain.";
            case 1451 -> "Data tidak bisa dihapus karena masih dipakai tabel lain.";
            case 1048 -> "Ada isian wajib yang tidak boleh kosong.";
            case 1265, 1366 -> "Isian tidak sesuai jenis data atau pilihan yang tersedia.";
            case 1292 -> "Format tanggal salah, gunakan yyyy-mm-dd atau yyyy-mm-dd hh:mm:ss.";
            case 3819 -> "Nilai tidak memenuhi aturan (misalnya harga/qty tidak boleh negatif atau nol).";
            default -> null;
        };
        JOptionPane.showMessageDialog(null, pesan == null ? e.getMessage() : pesan + "\n\n" + e.getMessage());
    }

    public boolean adaData(String tabel, String[] kunci, String[] nilaiKunci) {
        try {
            PreparedStatement cek = this.koneksidb.prepareStatement(
                    "SELECT 1 FROM " + tabel + " WHERE " + syaratKunci(kunci));
            isiKunci(cek, 1, nilaiKunci);
            return cek.executeQuery().next();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    // kunci yang dikosongkan tidak ikut dikirim, sehingga dibuat otomatis oleh database (auto_increment)
    public boolean simpanData(String tabel, String[] kunci, String[] nilaiKunci, String[] kolom, String[] nilai) {
        try {
            List<String> kunciTerisi = new ArrayList<>();
            List<String> nilaiKunciTerisi = new ArrayList<>();
            for (int i = 0; i < kunci.length; i++) {
                if (!kosong(nilaiKunci[i])) {
                    kunciTerisi.add(kunci[i]);
                    nilaiKunciTerisi.add(nilaiKunci[i]);
                }
            }
            String[] k = kunciTerisi.toArray(String[]::new);
            String[] nk = nilaiKunciTerisi.toArray(String[]::new);
            if (k.length == kunci.length && adaData(tabel, k, nk)) {
                JOptionPane.showMessageDialog(null, "data yang dimasukan sudah ada");
                return false;
            }

            StringBuilder daftarKolom = new StringBuilder();
            StringBuilder daftarTanda = new StringBuilder();
            for (String namaKunci : k) {
                daftarKolom.append(namaKunci).append(", ");
                daftarTanda.append("?, ");
            }
            for (int i = 0; i < kolom.length; i++) {
                daftarKolom.append(kolom[i]).append(i < kolom.length - 1 ? ", " : "");
                daftarTanda.append(tanda(nilai[i])).append(i < kolom.length - 1 ? ", " : "");
            }

            String sqlSimpan = "INSERT INTO " + tabel + " (" + daftarKolom + ") VALUES (" + daftarTanda + ")";
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlSimpan);
            isiKunci(perintah, 1, nk);
            isiParameter(perintah, nk.length + 1, nilai);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            tampilKesalahan(e);
            return false;
        }
    }

    public boolean ubahData(String tabel, String[] kunci, String[] nilaiKunci, String[] kolom, String[] nilai) {
        try {
            if (kolom.length == 0) {
                JOptionPane.showMessageDialog(null, "tidak ada isian yang bisa diubah");
                return false;
            }
            StringBuilder set = new StringBuilder();
            for (int i = 0; i < kolom.length; i++) {
                set.append(kolom[i]).append("=").append(tanda(nilai[i])).append(i < kolom.length - 1 ? ", " : "");
            }

            String sqlUbah = "UPDATE " + tabel + " SET " + set + " WHERE " + syaratKunci(kunci);
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlUbah);
            int posisi = isiParameter(perintah, 1, nilai);
            isiKunci(perintah, posisi, nilaiKunci);

            if (perintah.executeUpdate() == 0 && !adaData(tabel, kunci, nilaiKunci)) {
                JOptionPane.showMessageDialog(null, "data dengan " + teksKunci(kunci, nilaiKunci) + " tidak ditemukan");
                return false;
            }
            JOptionPane.showMessageDialog(null, "data berhasil diubah");
            return true;
        } catch (Exception e) {
            tampilKesalahan(e);
            return false;
        }
    }

    public boolean hapusData(String tabel, String[] kunci, String[] nilaiKunci) {
        try {
            String sqlHapus = "DELETE FROM " + tabel + " WHERE " + syaratKunci(kunci);
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            isiKunci(perintah, 1, nilaiKunci);

            if (perintah.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "data dengan " + teksKunci(kunci, nilaiKunci) + " tidak ditemukan");
                return false;
            }
            JOptionPane.showMessageDialog(null, "data berhasil dihapus");
            return true;
        } catch (Exception e) {
            tampilKesalahan(e);
            return false;
        }
    }

    // mengembalikan isi kolom untuk satu kunci, atau null kalau tidak ada
    public String[] cariData(String tabel, String[] kunci, String[] nilaiKunci, String[] kolom) {
        try {
            PreparedStatement cari = this.koneksidb.prepareStatement(
                    "SELECT * FROM " + tabel + " WHERE " + syaratKunci(kunci));
            isiKunci(cari, 1, nilaiKunci);
            ResultSet data = cari.executeQuery();
            if (!data.next()) {
                return null;
            }
            String[] hasil = new String[kolom.length];
            for (int i = 0; i < kolom.length; i++) {
                hasil[i] = data.getString(kolom[i]);
            }
            return hasil;
        } catch (Exception e) {
            return null;
        }
    }

    // kolom yang namanya diawali "password" ditampilkan sebagai ****
    public DefaultTableModel tampilData(String tabel, String[] kunci, String[] kolom, String[] judul) {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        for (String j : judul) {
            model.addColumn(j);
        }

        try {
            Statement tampil = this.koneksidb.createStatement();
            ResultSet barisData = tampil.executeQuery(
                    "SELECT * FROM " + tabel + " ORDER BY " + String.join(", ", kunci));
            while (barisData.next()) {
                Object[] isiBaris = new Object[kolom.length];
                for (int i = 0; i < kolom.length; i++) {
                    String nilai = barisData.getString(kolom[i]);
                    isiBaris[i] = kolom[i].startsWith("password") && nilai != null ? "****" : nilai;
                }
                model.addRow(isiBaris);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return model;
    }
}
