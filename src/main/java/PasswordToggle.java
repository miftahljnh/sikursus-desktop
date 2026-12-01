package util;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/**
 * Menambahkan ikon mata pada JPasswordField untuk menampilkan / menyembunyikan password.
 *
 * Pemakaian:
 *   panel.add(PasswordToggle.wrap(pwdPassword), gbc);   // gantikan panel.add(pwdPassword, gbc)
 *
 * Variabel pwdPassword tetap berupa JPasswordField, jadi getPassword() dan setText() berjalan seperti biasa.
 */
public final class PasswordToggle {
    private static final Color WARNA_IKON = new Color(107, 114, 128);
    private static final Color WARNA_IKON_AKTIF = new Color(194, 24, 91);

    private PasswordToggle() {}

    /** Membungkus field password dengan tombol mata di sisi kanan. Border asli field dipindah ke pembungkus. */
    public static JPanel wrap(final JPasswordField field) {
        final char echoAsli = field.getEchoChar() != 0 ? field.getEchoChar() : '\u2022';

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(true);
        panel.setBackground(field.getBackground());
        panel.setBorder(field.getBorder());               // border luar pindah ke panel
        field.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));

        final JButton btn = new JButton(new EyeIcon(false, WARNA_IKON));
        btn.setToolTipText("Tampilkan password");
        btn.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setFocusable(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(34, 24));

        btn.addActionListener(e -> {
            boolean sedangTampil = field.getEchoChar() == 0;
            if (sedangTampil) {                            // -> sembunyikan
                field.setEchoChar(echoAsli);
                btn.setIcon(new EyeIcon(false, WARNA_IKON));
                btn.setToolTipText("Tampilkan password");
            } else {                                       // -> tampilkan
                field.setEchoChar((char) 0);
                btn.setIcon(new EyeIcon(true, WARNA_IKON_AKTIF));
                btn.setToolTipText("Sembunyikan password");
            }
            field.requestFocusInWindow();
        });

        panel.add(field, BorderLayout.CENTER);
        panel.add(btn, BorderLayout.EAST);
        return panel;
    }

    /** Ikon mata yang digambar dengan Java2D. coret=true -> mata dicoret (password sedang terlihat). */
    private static final class EyeIcon implements Icon {
        private static final int W = 22, H = 16;
        private final boolean coret;
        private final Color warna;

        EyeIcon(boolean coret, Color warna) {
            this.coret = coret;
            this.warna = warna;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(warna);

            double cx = x + W / 2.0, cy = y + H / 2.0;

            // bentuk mata (kelopak atas & bawah)
            Path2D mata = new Path2D.Double();
            mata.moveTo(x + 1, cy);
            mata.quadTo(cx, cy - 12, x + W - 1, cy);
            mata.quadTo(cx, cy + 12, x + 1, cy);
            mata.closePath();
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(mata);

            // bola mata
            g2.fill(new Ellipse2D.Double(cx - 3, cy - 3, 6, 6));

            // coretan diagonal jika password sedang ditampilkan
            if (coret) {
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(x + 3, y + H - 1, x + W - 3, y + 1));
            }
            g2.dispose();
        }

        @Override public int getIconWidth() { return W; }
        @Override public int getIconHeight() { return H; }
    }
}