package frame;

/**
 * Form CRUD untuk tabel pelanggan.
 */
public class FramePelanggan extends FrameTabel {

    public FramePelanggan() {
        super("Frame Pelanggan", "pelanggan", "id_pelanggan", "Id Pelanggan",
            new Kolom("nama_pelanggan", "Nama Pelanggan", true),
            new Kolom("alamat_pelanggan", "Alamat", false),
            new Kolom("no_telp_pelanggan", "No. Telepon", false),
            new Kolom("email_pelanggan", "Email", true),
            new Kolom("username_pelanggan", "Username", true),
            new Kolom("password_pelanggan", "Password", true));
    }

    public static void main(String args[]) {
        tampilkan(FramePelanggan::new);
    }
}
