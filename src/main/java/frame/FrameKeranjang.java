package frame;

/**
 * Form CRUD untuk tabel keranjang.
 */
public class FrameKeranjang extends FrameTabel {

    public FrameKeranjang() {
        super("Frame Keranjang", "keranjang",
            Kolom.kunci("id_pelanggan", "Id Pelanggan"),
            Kolom.kunci("id_produk", "Id Produk"),
            new Kolom("qty", "Qty", false, "Kosongkan = 1"));
    }

    public static void main(String args[]) {
        tampilkan(FrameKeranjang::new);
    }
}
