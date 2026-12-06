package frame;

/**
 * Satu isian pada form: nama kolom di database, teks label, wajib diisi atau tidak,
 * perannya di form, dan petunjuk singkat (tooltip) yang boleh kosong.
 */
public record Kolom(String nama, String label, boolean wajib, Peran peran, String petunjuk) {

    /** ISIAN = isian biasa, KUNCI = bagian dari primary key, HITUNG = dihitung database (hanya tampil). */
    public enum Peran { ISIAN, KUNCI, HITUNG }

    public Kolom(String nama, String label, boolean wajib) {
        this(nama, label, wajib, Peran.ISIAN, null);
    }

    public Kolom(String nama, String label, boolean wajib, String petunjuk) {
        this(nama, label, wajib, Peran.ISIAN, petunjuk);
    }

    /** Kolom kunci yang harus diisi angka, dipakai untuk tabel dengan kunci gabungan. */
    public static Kolom kunci(String nama, String label) {
        return new Kolom(nama, label, true, Peran.KUNCI, null);
    }

    /** Kolom yang nilainya dihitung database (generated column), hanya ditampilkan. */
    public static Kolom hitung(String nama, String label) {
        return new Kolom(nama, label, false, Peran.HITUNG, "Dihitung otomatis oleh database");
    }

    boolean rahasia() {
        return nama.startsWith("password");
    }
}
