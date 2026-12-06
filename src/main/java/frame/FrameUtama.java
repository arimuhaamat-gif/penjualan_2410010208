package frame;

import java.util.function.Supplier;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

/**
 * Halaman utama: satu tombol untuk setiap form.
 */
public class FrameUtama extends JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrameUtama.class.getName());

    // ukuran terbesar tombol, supaya tidak menempel ke tepi saat layar penuh
    private static final int LEBAR_MAKS_TOMBOL = 460;
    private static final int TINGGI_MAKS_TOMBOL = 70;

    private record Menu(String judul, Supplier<JFrame> buatFrame) {
    }

    private static final Menu[] DAFTAR_MENU = {
        new Menu("Form Admin", FrameAdmin::new),
        new Menu("Form Owner", FrameOwner::new),
        new Menu("Form Pelanggan", FramePelanggan::new),
        new Menu("Form Produk", FrameProduk::new),
        new Menu("Form Keranjang", FrameKeranjang::new),
        new Menu("Form Pemesanan", FramePemesanan::new),
        new Menu("Form Detail Pemesanan", FrameDetailPemesanan::new),
        new Menu("Form Pembayaran", FramePembayaran::new),
        new Menu("Form Invoice", FrameInvoice::new),
    };

    public FrameUtama() {
        initComponents();
        this.setLocationRelativeTo(null);
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Penjualan 2410010208");

        JLabel jLabel1 = new JLabel("Halaman Utama");
        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        GroupLayout.ParallelGroup kolomKiri = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
        GroupLayout.ParallelGroup kolomKanan = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
        GroupLayout.SequentialGroup barisTombol = layout.createSequentialGroup()
                .addGap(12, 12, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(40, 40, 80);

        for (int i = 0; i < DAFTAR_MENU.length; i += 2) {
            JButton kiri = buatTombol(DAFTAR_MENU[i]);
            kolomKiri.addComponent(kiri, 270, 270, LEBAR_MAKS_TOMBOL);
            GroupLayout.ParallelGroup baris = layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(kiri, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, TINGGI_MAKS_TOMBOL);
            if (i + 1 < DAFTAR_MENU.length) {
                JButton kanan = buatTombol(DAFTAR_MENU[i + 1]);
                kolomKanan.addComponent(kanan, 270, 270, LEBAR_MAKS_TOMBOL);
                baris.addComponent(kanan, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, TINGGI_MAKS_TOMBOL);
            }
            if (i > 0) {
                barisTombol.addGap(20, 20, 60);
            }
            barisTombol.addGroup(baris);
        }
        barisTombol.addContainerGap(34, Short.MAX_VALUE);

        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.CENTER)
            .addComponent(jLabel1)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, Short.MAX_VALUE)
                .addGroup(kolomKiri)
                .addGap(38, 38, 80)
                .addGroup(kolomKanan)
                .addGap(26, 26, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(barisTombol);

        pack();
        // ukuran awal jadi ukuran terkecil; jendela bisa diperbesar sampai layar penuh
        setMinimumSize(getSize());
        SkalaFont.pasang(this);
    }

    private JButton buatTombol(Menu menu) {
        JButton tombol = new JButton(menu.judul());
        tombol.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15));
        tombol.addActionListener(evt -> bukaForm(menu.buatFrame().get()));
        return tombol;
    }

    // form dibuka dengan ukuran dan posisi yang sama seperti halaman utama (termasuk layar penuh)
    private void bukaForm(JFrame form) {
        form.setBounds(getBounds());
        form.setExtendedState(getExtendedState());
        form.setVisible(true);
    }

    static void pasangNimbus() {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
    }

    public static void main(String args[]) {
        FrameTabel.tampilkan(FrameUtama::new);
    }
}
