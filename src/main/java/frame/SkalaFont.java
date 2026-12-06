package frame;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JTable;

/**
 * Memperbesar semua tulisan di jendela mengikuti ukuran jendela.
 * Ukuran jendela saat dipasang dianggap skala 1.
 */
public final class SkalaFont {

    private static final String FONT_DASAR = "fontDasar";
    private static final String TINGGI_BARIS_DASAR = "tinggiBarisDasar";
    private static final double SKALA_MAKS = 1.8;

    private SkalaFont() {
    }

    public static void pasang(JFrame frame) {
        int lebarDasar = frame.getWidth();
        int tinggiDasar = frame.getHeight();
        simpanFontDasar(frame.getContentPane());

        double[] skalaSekarang = {1.0};
        frame.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                double skala = Math.min((double) frame.getWidth() / lebarDasar,
                        (double) frame.getHeight() / tinggiDasar);
                skala = Math.max(1.0, Math.min(SKALA_MAKS, skala));
                if (Math.abs(skala - skalaSekarang[0]) >= 0.02) {
                    skalaSekarang[0] = skala;
                    terapkan(frame.getContentPane(), skala);
                    frame.getContentPane().revalidate();
                }
            }
        });
    }

    private static void simpanFontDasar(Component komponen) {
        if (komponen instanceof JComponent jc && komponen.getFont() != null) {
            jc.putClientProperty(FONT_DASAR, komponen.getFont());
            if (komponen instanceof JTable tabel) {
                tabel.putClientProperty(TINGGI_BARIS_DASAR, tabel.getRowHeight());
            }
        }
        if (komponen instanceof Container wadah) {
            for (Component anak : wadah.getComponents()) {
                simpanFontDasar(anak);
            }
        }
    }

    private static void terapkan(Component komponen, double skala) {
        if (komponen instanceof JComponent jc && jc.getClientProperty(FONT_DASAR) instanceof Font dasar) {
            jc.setFont(dasar.deriveFont((float) (dasar.getSize2D() * skala)));
            if (komponen instanceof JTable tabel && tabel.getClientProperty(TINGGI_BARIS_DASAR) instanceof Integer tinggi) {
                tabel.setRowHeight((int) Math.round(tinggi * skala));
            }
        }
        if (komponen instanceof Container wadah) {
            for (Component anak : wadah.getComponents()) {
                terapkan(anak, skala);
            }
        }
    }
}
