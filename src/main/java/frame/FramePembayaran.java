package frame;

/**
 * Form CRUD untuk tabel pembayaran.
 */
public class FramePembayaran extends FrameTabel {

    public FramePembayaran() {
        super("Frame Pembayaran", "pembayaran", "id_pembayaran", "Id Pembayaran",
            new Kolom("id_pemesanan", "Id Pemesanan", true),
            new Kolom("tanggal_pembayaran", "Tanggal Bayar", false, "yyyy-mm-dd hh:mm:ss, kosongkan = sekarang"),
            new Kolom("metode_pembayaran", "Metode", true, "transfer_bank / e_wallet / cod"),
            new Kolom("jumlah_bayar", "Jumlah Bayar", true),
            new Kolom("bukti_pembayaran", "Bukti Bayar", false, "Nama file atau URL bukti"),
            new Kolom("status_pembayaran", "Status", false, "menunggu_verifikasi / lunas / ditolak"));
    }

    public static void main(String args[]) {
        tampilkan(FramePembayaran::new);
    }
}
