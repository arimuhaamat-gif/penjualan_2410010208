package frame;

/**
 * Form CRUD untuk tabel invoice.
 */
public class FrameInvoice extends FrameTabel {

    public FrameInvoice() {
        super("Frame Invoice", "invoice", "id_invoice", "Id Invoice",
            new Kolom("id_pembayaran", "Id Pembayaran", true),
            new Kolom("no_invoice", "No. Invoice", true),
            new Kolom("kode_bayar", "Kode Bayar", false),
            new Kolom("tanggal_invoice", "Tanggal Invoice", false, "yyyy-mm-dd hh:mm:ss, kosongkan = sekarang"));
    }

    public static void main(String args[]) {
        tampilkan(FrameInvoice::new);
    }
}
