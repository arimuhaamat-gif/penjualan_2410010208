package frame;

/**
 * Form CRUD untuk tabel detail_pemesanan.
 */
public class FrameDetailPemesanan extends FrameTabel {

    public FrameDetailPemesanan() {
        super("Frame Detail Pemesanan", "detail_pemesanan", "id_detail", "Id Detail",
            new Kolom("id_pemesanan", "Id Pemesanan", true),
            new Kolom("id_produk", "Id Produk", true),
            new Kolom("qty", "Qty", true),
            new Kolom("harga_satuan", "Harga Satuan", true),
            Kolom.hitung("subtotal", "Subtotal"));
    }

    public static void main(String args[]) {
        tampilkan(FrameDetailPemesanan::new);
    }
}
