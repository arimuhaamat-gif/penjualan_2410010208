package frame;

/**
 * Form CRUD untuk tabel admin.
 */
public class FrameAdmin extends FrameTabel {

    public FrameAdmin() {
        super("Frame Admin", "admin", "id_admin", "Id Admin",
            new Kolom("nama_admin", "Nama Admin", true),
            new Kolom("email_admin", "Email", true),
            new Kolom("username_admin", "Username", true),
            new Kolom("password_admin", "Password", true));
    }

    public static void main(String args[]) {
        tampilkan(FrameAdmin::new);
    }
}
