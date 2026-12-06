package frame;

/**
 * Form CRUD untuk tabel pemesanan.
 */
public class FramePemesanan extends FrameTabel {

    public FramePemesanan() {
        super("Frame Pemesanan", "pemesanan", "id_pemesanan", "Id Pemesanan",
            new Kolom("id_pelanggan", "Id Pelanggan", true),
            new Kolom("tanggal_pesanan", "Tanggal Pesanan", false, "yyyy-mm-dd hh:mm:ss, kosongkan = sekarang"),
            new Kolom("alamat_kirim", "Alamat Kirim", false),
            new Kolom("status_pesanan", "Status", false,
                "menunggu_pembayaran / diproses / dikirim / selesai / dibatalkan"));
    }

    public static void main(String args[]) {
        tampilkan(FramePemesanan::new);
    }
}
