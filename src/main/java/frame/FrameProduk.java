package frame;

/**
 * Form CRUD untuk tabel produk.
 */
public class FrameProduk extends FrameTabel {

    public FrameProduk() {
        super("Frame Produk", "produk", "id_produk", "Id Produk",
            new Kolom("id_admin", "Id Admin", false),
            new Kolom("nama_produk", "Nama Produk", true),
            new Kolom("harga_produk", "Harga", true),
            new Kolom("stok_produk", "Stok", false, "Kosongkan = 0"),
            new Kolom("gambar_produk", "Gambar", false, "Nama file atau URL gambar"),
            new Kolom("deskripsi_produk", "Deskripsi", false));
    }

    public static void main(String args[]) {
        tampilkan(FrameProduk::new);
    }
}
