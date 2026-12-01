package view;

import dao.UserDAO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.FotoProfilUtil;
import util.PasswordToggle;
import util.UserSession;

/**
 * UAS I - Halaman "Profil Saya".
 * Data diambil langsung dari session user yang sedang login (UserSession),
 * bukan dari pilihan tabel.
 */
public class ProfilFrame extends JFrame {

    private static final Color PINK_TUA   = new Color(190, 24, 93);
    private static final Color PINK_BORDER = new Color(244, 114, 182);
    private static final Color PINK_BG    = new Color(253, 242, 248);
    private static final Color TEKS_GELAP = new Color(136, 19, 55);
    private static final int UKURAN_FOTO  = 150;

    private static final Pattern POLA_EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern POLA_HP    = Pattern.compile("^\\+?[0-9]{8,15}$");

    private final UserDAO userDAO = new UserDAO();

    // Info akun (read-only)
    private final JTextField txtUsername = new JTextField(20);
    private final JTextField txtRole     = new JTextField(20);
    private final JTextField txtStatus   = new JTextField(20);

    // Data profil (bisa diedit)
    private final JTextField txtNama  = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtNoHp  = new JTextField(20);
    private final JLabel lblFoto = new JLabel("Belum ada foto", SwingConstants.CENTER);
    private final JButton btnPilihFoto = tombol("Pilih Foto...", new Color(0x6C, 0x84, 0xA8));
    private final JButton btnSimpan = tombol("Simpan Perubahan", new Color(236, 64, 122));

    // Ganti password
    private final JPasswordField pwdLama       = new JPasswordField(20);
    private final JPasswordField pwdBaru       = new JPasswordField(20);
    private final JPasswordField pwdKonfirmasi = new JPasswordField(20);
    private final JButton btnGanti = tombol("Ganti Password", new Color(0x1E, 0x5F, 0xC8));

    private File fotoBaru; // foto yang dipilih tetapi belum disimpan

    public ProfilFrame() {
        initComponents();
        setLocationRelativeTo(null);
        muatData();
    }

    // ==================== UI ====================

    private void initComponents() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(PINK_BG);

        // Judul
        JLabel lblJudul = new JLabel("Profil Saya");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setForeground(PINK_TUA);
        lblJudul.setBorder(BorderFactory.createEmptyBorder(14, 20, 0, 20));
        add(lblJudul, BorderLayout.NORTH);

        // Panel foto (kiri)
        JPanel panelFoto = new JPanel();
        panelFoto.setLayout(new BoxLayout(panelFoto, BoxLayout.Y_AXIS));
        panelFoto.setBackground(PINK_BG);
        panelFoto.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));

        lblFoto.setPreferredSize(new Dimension(UKURAN_FOTO, UKURAN_FOTO));
        lblFoto.setMinimumSize(new Dimension(UKURAN_FOTO, UKURAN_FOTO));
        lblFoto.setMaximumSize(new Dimension(UKURAN_FOTO, UKURAN_FOTO));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(Color.WHITE);
        lblFoto.setForeground(Color.GRAY);
        lblFoto.setBorder(BorderFactory.createLineBorder(PINK_BORDER, 2));
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelFoto.add(new JLabel(" "));
        panelFoto.add(lblFoto);
        panelFoto.add(Box.createVerticalStrut(10));
        panelFoto.add(btnPilihFoto);
        panelFoto.add(Box.createVerticalGlue());
        add(panelFoto, BorderLayout.WEST);

        // Panel form (tengah): 3 bagian
        JPanel panelForm = new JPanel();
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));
        panelForm.setBackground(PINK_BG);
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 20));

        // --- Informasi Akun (read-only) ---
        JPanel pAkun = panelBagian("Informasi Akun");
        for (JTextField t : new JTextField[]{txtUsername, txtRole, txtStatus}) {
            t.setEditable(false);
            t.setBackground(new Color(243, 244, 246));
        }
        tambahBaris(pAkun, 0, "Username", txtUsername);
        tambahBaris(pAkun, 1, "Role", txtRole);
        tambahBaris(pAkun, 2, "Status Akun", txtStatus);

        // --- Edit Profil (Bagian A) ---
        JPanel pProfil = panelBagian("Edit Profil");
        tambahBaris(pProfil, 0, "Nama Lengkap", txtNama);
        tambahBaris(pProfil, 1, "Email", txtEmail);
        tambahBaris(pProfil, 2, "No. HP", txtNoHp);
        tambahTombol(pProfil, 3, btnSimpan);

        // --- Ganti Password (Bagian B) ---
        JPanel pPassword = panelBagian("Ganti Password");
        Font fontIsi = new Font("Segoe UI", Font.PLAIN, 13);
        pwdLama.setFont(fontIsi);
        pwdBaru.setFont(fontIsi);
        pwdKonfirmasi.setFont(fontIsi);
        tambahBaris(pPassword, 0, "Password Lama", PasswordToggle.wrap(pwdLama));
        tambahBaris(pPassword, 1, "Password Baru", PasswordToggle.wrap(pwdBaru));
        tambahBaris(pPassword, 2, "Konfirmasi Password Baru", PasswordToggle.wrap(pwdKonfirmasi));
        tambahTombol(pPassword, 3, btnGanti);

        panelForm.add(pAkun);
        panelForm.add(Box.createVerticalStrut(8));
        panelForm.add(pProfil);
        panelForm.add(Box.createVerticalStrut(8));
        panelForm.add(pPassword);
        add(panelForm, BorderLayout.CENTER);

        pack();

        // Event
        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnSimpan.addActionListener(e -> simpanProfil());
        btnGanti.addActionListener(e -> gantiPassword());
    }

    private JPanel panelBagian(String judul) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(PINK_BORDER), judul,
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), PINK_TUA),
                BorderFactory.createEmptyBorder(4, 8, 6, 8)));
        return p;
    }

    private void tambahBaris(JPanel p, int baris, String label, JComponent isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.gridy = baris;

        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(TEKS_GELAP);
        l.setPreferredSize(new Dimension(180, 24)); // lebar label seragam agar kolom input sejajar
        g.gridx = 0; g.anchor = GridBagConstraints.WEST; g.weightx = 0;
        p.add(l, g);

        isi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(isi, g);
    }

    private void tambahTombol(JPanel p, int baris, JButton b) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1; g.gridy = baris;
        g.insets = new Insets(6, 4, 2, 4);
        g.anchor = GridBagConstraints.EAST;
        p.add(b, g);
    }

    private static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(160, 30));
        return b;
    }

    // ==================== Data ====================

    /** Mengisi form dari session user yang sedang login. */
    private void muatData() {
        User u = UserSession.getCurrentUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Session tidak ditemukan. Silakan login ulang.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        txtUsername.setText(u.getUsername());
        txtRole.setText(u.getRole());
        txtStatus.setText(u.isAktif() ? "Aktif" : "Nonaktif");
        txtNama.setText(nvl(u.getNamaLengkap()));
        txtEmail.setText(nvl(u.getEmail()));
        txtNoHp.setText(nvl(u.getNoHp()));
        tampilkanFoto(FotoProfilUtil.muat(u.getFotoProfil(), UKURAN_FOTO));
        fotoBaru = null;
    }

    private void tampilkanFoto(ImageIcon icon) {
        if (icon == null) {
            lblFoto.setIcon(null);
            lblFoto.setText("Belum ada foto");
        } else {
            lblFoto.setText(null);
            lblFoto.setIcon(icon);
        }
    }

    // ==================== Aksi ====================

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Foto Profil");
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        try {
            FotoProfilUtil.validasi(f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Foto Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        fotoBaru = f;
        tampilkanFoto(FotoProfilUtil.muat(f, UKURAN_FOTO));
    }

    /** Bagian A - Simpan Perubahan profil. */
    private void simpanProfil() {
        User sesi = UserSession.getCurrentUser();
        if (sesi == null) {
            JOptionPane.showMessageDialog(this, "Session tidak ditemukan. Silakan login ulang.");
            return;
        }

        String nama  = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp  = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            peringatan("Nama lengkap wajib diisi.", txtNama);
            return;
        }
        if (!email.isEmpty() && !POLA_EMAIL.matcher(email).matches()) {
            peringatan("Format email tidak valid. Contoh: operator@gmail.com", txtEmail);
            return;
        }
        if (!noHp.isEmpty() && !POLA_HP.matcher(noHp).matches()) {
            peringatan("No. HP harus berupa angka 8-15 digit. Contoh: 08123456789", txtNoHp);
            return;
        }

        try {
            String foto = sesi.getFotoProfil();
            if (fotoBaru != null) {
                foto = FotoProfilUtil.simpan(fotoBaru, sesi.getIdUser());
            }

            User baru = new User(sesi.getIdUser(), sesi.getUsername(), sesi.getRole(), sesi.isAktif(),
                    nama, email.isEmpty() ? null : email, noHp.isEmpty() ? null : noHp, foto);

            if (userDAO.updateProfil(baru)) {
                // refresh session dengan data terbaru dari database
                User terbaru = userDAO.findById(sesi.getIdUser());
                if (terbaru != null) UserSession.setCurrentUser(terbaru);
                muatData();
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Tidak ada data yang diperbarui.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan foto: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Bagian B - Ganti Password. */
    private void gantiPassword() {
        User sesi = UserSession.getCurrentUser();
        if (sesi == null) {
            JOptionPane.showMessageDialog(this, "Session tidak ditemukan. Silakan login ulang.");
            return;
        }

        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konf = pwdKonfirmasi.getPassword();
        try {
            userDAO.changePassword(sesi.getIdUser(), lama, baru, konf);
            pwdLama.setText("");
            pwdBaru.setText("");
            pwdKonfirmasi.setText("");
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diganti.\nGunakan password baru saat login berikutnya.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            // pesan validasi dari DAO (password lama salah, kosong, konfirmasi beda, sama dengan lama)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengakses database: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konf, '\0');
        }
    }

    private void peringatan(String pesan, JComponent fokus) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
        fokus.requestFocus();
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }
}