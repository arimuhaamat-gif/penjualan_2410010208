package frame;

import crud.Crud;
import java.util.Arrays;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Tampilan dasar semua form CRUD: judul, baris label + isian, tombol
 * SIMPAN / UBAH / HAPUS, lalu tabel data di bawahnya.
 * Mendukung tabel dengan satu ID auto_increment maupun tabel dengan kunci gabungan.
 */
public abstract class FrameTabel extends javax.swing.JFrame {

    private static final java.awt.Font FONT_JUDUL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18);
    private static final java.awt.Font FONT_LABEL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15);
    private static final java.awt.Font FONT_TOMBOL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14);
    private static final java.awt.Font FONT_ISIAN = new java.awt.Font("Segoe UI", 0, 14);

    // lebar terbesar isian dan tombol, supaya tidak menempel ke tepi saat layar penuh
    private static final int LEBAR_MAKS_ISIAN = 750;
    private static final int LEBAR_MAKS_TOMBOL = 240;

    private final String tabel;
    // true = kunci tunggal auto_increment yang boleh dikosongkan saat SIMPAN
    private final boolean idOtomatis;
    // semua isian form berurutan; sama dengan urutan kolom pada tabel data
    private final Kolom[] semuaKolom;
    private final int[] posisiKunci;
    private final int[] posisiIsian;

    private final Crud Perintah;
    private JTextField[] TxtIsian;
    private JTable TableData;

    /** Form untuk tabel dengan satu kolom ID auto_increment. */
    protected FrameTabel(String judul, String tabel, String kolomId, String labelId, Kolom... daftarKolom) {
        this(judul, tabel, true, gabung(new Kolom(kolomId, labelId, false, Kolom.Peran.KUNCI, null), daftarKolom));
    }

    /** Form untuk tabel dengan kunci gabungan: tandai kolom kuncinya dengan {@link Kolom#kunci}. */
    protected FrameTabel(String judul, String tabel, Kolom... daftarKolom) {
        this(judul, tabel, false, daftarKolom);
    }

    private FrameTabel(String judul, String tabel, boolean idOtomatis, Kolom[] semuaKolom) {
        this.tabel = tabel;
        this.idOtomatis = idOtomatis;
        this.semuaKolom = semuaKolom;
        this.posisiKunci = cariPosisi(Kolom.Peran.KUNCI);
        this.posisiIsian = cariPosisi(Kolom.Peran.ISIAN);

        setTitle(judul);
        initComponents(judul);
        Perintah = new Crud();
        tampilData();
        this.setLocationRelativeTo(null);
    }

    private static Kolom[] gabung(Kolom pertama, Kolom[] sisa) {
        Kolom[] hasil = new Kolom[sisa.length + 1];
        hasil[0] = pertama;
        System.arraycopy(sisa, 0, hasil, 1, sisa.length);
        return hasil;
    }

    private int[] cariPosisi(Kolom.Peran peran) {
        return java.util.stream.IntStream.range(0, semuaKolom.length)
                .filter(i -> semuaKolom[i].peran() == peran).toArray();
    }

    private String[] nama(int[] posisi) {
        return Arrays.stream(posisi).mapToObj(i -> semuaKolom[i].nama()).toArray(String[]::new);
    }

    private String[] nilai(int[] posisi) {
        return Arrays.stream(posisi).mapToObj(i -> TxtIsian[i].getText()).toArray(String[]::new);
    }

    private void tampilData() {
        String[] namaKolom = Arrays.stream(semuaKolom).map(Kolom::nama).toArray(String[]::new);
        String[] judulKolom = Arrays.stream(semuaKolom).map(Kolom::label).toArray(String[]::new);
        TableData.setModel(Perintah.tampilData(tabel, nama(posisiKunci), namaKolom, judulKolom));
    }

    private String teksLabel(Kolom k) {
        if (k.peran() == Kolom.Peran.KUNCI && idOtomatis) {
            return k.label() + " (kosongkan = otomatis)";
        }
        if (k.peran() == Kolom.Peran.HITUNG) {
            return k.label() + " (otomatis)";
        }
        return k.label() + (k.wajib() ? " *" : "");
    }

    private void initComponents(String judul) {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel jLabelJudul = new JLabel(judul);
        jLabelJudul.setFont(FONT_JUDUL);

        JLabel[] jLabel = new JLabel[semuaKolom.length];
        TxtIsian = new JTextField[semuaKolom.length];
        java.awt.event.KeyAdapter cariSaatMengetik = new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                TxtKunciKeyReleased();
            }
        };
        for (int i = 0; i < semuaKolom.length; i++) {
            Kolom k = semuaKolom[i];
            jLabel[i] = new JLabel(teksLabel(k));
            jLabel[i].setFont(FONT_LABEL);
            TxtIsian[i] = k.rahasia() ? new JPasswordField() : new JTextField();
            TxtIsian[i].setFont(FONT_ISIAN);
            TxtIsian[i].setToolTipText(k.petunjuk());
            if (k.peran() == Kolom.Peran.KUNCI) {
                TxtIsian[i].addKeyListener(cariSaatMengetik);
            } else if (k.peran() == Kolom.Peran.HITUNG) {
                TxtIsian[i].setEditable(false);
            }
        }

        JButton jButtonSimpan = new JButton("SIMPAN");
        jButtonSimpan.addActionListener(evt -> jButtonSimpanActionPerformed());
        JButton jButtonUbah = new JButton("UBAH");
        jButtonUbah.addActionListener(evt -> jButtonUbahActionPerformed());
        JButton jButtonHapus = new JButton("HAPUS");
        jButtonHapus.addActionListener(evt -> jButtonHapusActionPerformed());
        jButtonSimpan.setFont(FONT_TOMBOL);
        jButtonUbah.setFont(FONT_TOMBOL);
        jButtonHapus.setFont(FONT_TOMBOL);

        TableData = new JTable();
        TableData.getTableHeader().setReorderingAllowed(false);
        TableData.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableDataMouseClicked();
            }
        });
        JScrollPane jScrollPane1 = new JScrollPane(TableData);

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        GroupLayout.ParallelGroup kolomLabel = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
        GroupLayout.ParallelGroup kolomIsian = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
        GroupLayout.SequentialGroup barisForm = layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelJudul)
                .addGap(33, 33, 33);

        for (int i = 0; i < TxtIsian.length; i++) {
            kolomLabel.addComponent(jLabel[i]);
            kolomIsian.addComponent(TxtIsian[i], 236, 236, LEBAR_MAKS_ISIAN);
            if (i > 0) {
                barisForm.addGap(18, 18, 18);
            }
            barisForm.addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel[i])
                    .addComponent(TxtIsian[i], GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE));
        }

        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(71, 71, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(kolomLabel)
                        .addGap(40, 40, 40)
                        .addGroup(kolomIsian))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButtonSimpan, 142, 142, LEBAR_MAKS_TOMBOL)
                        .addGap(30, 30, 30)
                        .addComponent(jButtonUbah, 142, 142, LEBAR_MAKS_TOMBOL)
                        .addGap(30, 30, 30)
                        .addComponent(jButtonHapus, 142, 142, LEBAR_MAKS_TOMBOL)))
                .addGap(68, 68, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabelJudul)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(barisForm
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonSimpan)
                    .addComponent(jButtonUbah)
                    .addComponent(jButtonHapus))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 196, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        // ukuran awal jadi ukuran terkecil; jendela bisa diperbesar sampai layar penuh
        setMinimumSize(getSize());
        SkalaFont.pasang(this);
    }

    // mengembalikan false dan memberi tahu pengguna kalau ada isian wajib yang kosong
    private boolean cekIsianWajib() {
        for (int i : posisiIsian) {
            if (semuaKolom[i].wajib() && TxtIsian[i].getText().isBlank()) {
                JOptionPane.showMessageDialog(null, semuaKolom[i].label() + " Belum Diisi");
                TxtIsian[i].requestFocus();
                return false;
            }
        }
        return true;
    }

    // saat SIMPAN, ID otomatis boleh kosong; selain itu semua kunci wajib berupa angka
    private boolean cekKunci(boolean sedangSimpan) {
        for (int i : posisiKunci) {
            String isi = TxtIsian[i].getText().trim();
            if (isi.isEmpty()) {
                if (sedangSimpan && idOtomatis) {
                    continue;
                }
                JOptionPane.showMessageDialog(null, idOtomatis
                        ? "Silahkan Pilih Data Terlebih Dahulu"
                        : semuaKolom[i].label() + " Belum Diisi");
                TxtIsian[i].requestFocus();
                return false;
            }
            if (!isi.matches("\\d+")) {
                JOptionPane.showMessageDialog(null, semuaKolom[i].label() + " harus berupa angka");
                TxtIsian[i].requestFocus();
                return false;
            }
        }
        return true;
    }

    private void kosongkanForm() {
        for (JTextField isian : TxtIsian) {
            isian.setText(null);
        }
        TableData.clearSelection();
        TxtIsian[posisiKunci[0]].requestFocus();
    }

    private void isiForm(String[] nilaiKunci) {
        String[] namaKolom = Arrays.stream(semuaKolom).map(Kolom::nama).toArray(String[]::new);
        String[] data = Perintah.cariData(tabel, nama(posisiKunci), nilaiKunci, namaKolom);
        if (data != null) {
            for (int i = 0; i < TxtIsian.length; i++) {
                TxtIsian[i].setText(data[i]);
            }
        }
    }

    private void jButtonSimpanActionPerformed() {
        if (cekKunci(true) && cekIsianWajib()) {
            if (Perintah.simpanData(tabel, nama(posisiKunci), nilai(posisiKunci), nama(posisiIsian), nilai(posisiIsian))) {
                kosongkanForm();
                tampilData();
            }
        }
    }

    private void jButtonUbahActionPerformed() {
        if (cekKunci(false) && cekIsianWajib()) {
            if (Perintah.ubahData(tabel, nama(posisiKunci), nilai(posisiKunci), nama(posisiIsian), nilai(posisiIsian))) {
                tampilData();
                isiForm(nilai(posisiKunci));
            }
        }
    }

    private void jButtonHapusActionPerformed() {
        if (cekKunci(false)) {
            String[] nilaiKunci = nilai(posisiKunci);
            StringBuilder teks = new StringBuilder();
            for (int j = 0; j < posisiKunci.length; j++) {
                teks.append(j == 0 ? "" : " dan ").append(semuaKolom[posisiKunci[j]].label())
                        .append(" ").append(nilaiKunci[j].trim());
            }
            int jawab = JOptionPane.showConfirmDialog(null,
                    "Yakin hapus data dengan " + teks + "?", "Hapus Data",
                    JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION && Perintah.hapusData(tabel, nama(posisiKunci), nilaiKunci)) {
                kosongkanForm();
                tampilData();
            }
        }
    }

    // data langsung dimuat begitu semua kunci terisi angka
    private void TxtKunciKeyReleased() {
        String[] nilaiKunci = nilai(posisiKunci);
        if (Arrays.stream(nilaiKunci).allMatch(n -> n.trim().matches("\\d+"))) {
            isiForm(Arrays.stream(nilaiKunci).map(String::trim).toArray(String[]::new));
        }
    }

    private void TableDataMouseClicked() {
        int baris = TableData.getSelectedRow();
        if (baris >= 0) {
            String[] nilaiKunci = Arrays.stream(posisiKunci)
                    .mapToObj(i -> String.valueOf(TableData.getValueAt(baris, i))).toArray(String[]::new);
            isiForm(nilaiKunci);
        }
    }

    protected static void tampilkan(java.util.function.Supplier<? extends javax.swing.JFrame> buatFrame) {
        FrameUtama.pasangNimbus();
        java.awt.EventQueue.invokeLater(() -> buatFrame.get().setVisible(true));
    }
}
