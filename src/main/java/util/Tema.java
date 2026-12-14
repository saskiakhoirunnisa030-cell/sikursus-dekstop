package util;

import java.awt.*;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicButtonUI;

/** Warna seragam untuk semua jendela aplikasi. Ubah warna cukup di sini. */
public final class Tema {
    public static final Color MAROON = new Color(136, 14, 79);
    public static final Color LATAR = new Color(245, 238, 245);
    private static final Color BIRU = new Color(30, 136, 229);
    private static final Color MERAH = new Color(229, 57, 53);
    private static final Color ORANYE = new Color(230, 81, 0);
    private static final Color HIJAU = new Color(46, 125, 50);

    private Tema() {}

    /** Dipanggil sekali dari main: setiap jendela di package view otomatis diberi tema. */
    public static void pasang() {
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == WindowEvent.WINDOW_OPENED) {
                Object w = e.getSource();
                if (w instanceof JFrame && w.getClass().getName().startsWith("view.")) {
                    terapkan(((JFrame) w).getContentPane());
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    private static void terapkan(Component c) {
        if (c instanceof JComboBox) return;
        if (c instanceof JScrollBar) return;
        if ((c instanceof JPanel || c instanceof JRadioButton || c instanceof JCheckBox)
                && c.getBackground() instanceof UIResource) {
            c.setBackground(LATAR);
        }
        if (c instanceof JButton) tombol((JButton) c);
        if (c instanceof JTable) {
            JTable t = (JTable) c;
            t.setSelectionBackground(MAROON);
            t.setSelectionForeground(Color.WHITE);
            if (t.getTableHeader() != null) {
                t.getTableHeader().setBackground(LATAR);
                t.getTableHeader().setForeground(MAROON);
            }
        }
        if (c instanceof Container) {
            for (Component anak : ((Container) c).getComponents()) terapkan(anak);
        }
    }

    private static void tombol(JButton b) {
        String t = b.getText();
        if (t == null || t.isEmpty()) return;
        Color warna = t.startsWith("Cetak") ? HIJAU
                : t.equals("Ubah") || t.equals("Cari") ? BIRU
                : t.equals("Hapus") ? MERAH
                : t.equals("Reset") || t.equals("Refresh") || t.equals("Bersihkan") || t.equals("Tutup") ? ORANYE
                : MAROON;
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }
}
