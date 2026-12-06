package frame;

/**
 * Form CRUD untuk tabel owner.
 */
public class FrameOwner extends FrameTabel {

    public FrameOwner() {
        super("Frame Owner", "owner", "id_owner", "Id Owner",
            new Kolom("nama_owner", "Nama Owner", true),
            new Kolom("email_owner", "Email", true),
            new Kolom("username_owner", "Username", true),
            new Kolom("password_owner", "Password", true));
    }

    public static void main(String args[]) {
        tampilkan(FrameOwner::new);
    }
}
