package view;

import util.Tema;
import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.User;
import util.ProfilValidator;
import util.UserSession;

/**
 * Halaman Profil: tab "Edit Profil" dan tab "Ganti Password".
 * Dibuka dari menu Akun > Profil Saya.
 */
public class ProfilFrame extends JFrame {

    private final Color warnaHeader = Tema.LAVENDER;
    private final Color warnaTombol = Tema.MINT;
    private final Color warnaField = Tema.FIELD;
    private final Color latar = Tema.LATAR;

    private final UserDAO userDAO = new UserDAO();
    private final Runnable setelahSimpan;   // dipanggil supaya dashboard memperbarui nama
    private User user;

    // tab edit profil
    private JTextField txtUsername;
    private JTextField txtRole;
    private JTextField txtStatus;
    private JLabel lblFoto;
    private byte[] fotoSaatIni;      // foto yang sedang tampil (null = belum ada)
    private boolean fotoDiubah;      // true kalau user pilih/hapus foto dan belum disimpan
    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JButton btnSimpanProfil;

    // tab ganti password
    private JPasswordField pwdLama;
    private JPasswordField pwdBaru;
    private JPasswordField pwdKonfirmasi;
    private JCheckBox chkTampil;
    private JButton btnGantiPassword;

    public ProfilFrame(Runnable setelahSimpan) {
        this.setelahSimpan = setelahSimpan;
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        user = UserSession.getCurrentUser();
        buatTampilan();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login ulang.");
            return;
        }
        isiForm();
    }

    public ProfilFrame() {
        this(null);
    }

    // ===================== TAMPILAN =====================

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(latar);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(warnaHeader);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel judul = new JLabel("Profil Saya");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Tema.TEKS);
        header.add(judul, BorderLayout.WEST);
        utama.add(header, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tab.addTab("Edit Profil", buatTabProfil());
        tab.addTab("Ganti Password", buatTabPassword());
        utama.add(tab, BorderLayout.CENTER);

        setContentPane(utama);
    }

    private JPanel buatTabProfil() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(latar);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(latar);
        form.setBorder(new EmptyBorder(20, 28, 8, 28));

        txtUsername = isian(new JTextField());
        txtUsername.setEditable(false);
        txtUsername.setBackground(Tema.NONAKTIF);
        txtRole = isian(new JTextField());
        txtRole.setEditable(false);
        txtRole.setBackground(Tema.NONAKTIF);
        txtStatus = isian(new JTextField());
        txtStatus.setEditable(false);
        txtStatus.setBackground(Tema.NONAKTIF);
        txtNama = isian(new JTextField());
        txtEmail = isian(new JTextField());
        txtNoHp = isian(new JTextField());

        baris(form, 0, "Username", txtUsername);
        baris(form, 1, "Role", txtRole);
        baris(form, 2, "Status Akun", txtStatus);
        baris(form, 3, "Nama Lengkap *", txtNama);
        baris(form, 4, "Email", txtEmail);
        baris(form, 5, "No HP", txtNoHp);
        panel.add(buatPanelFoto(), BorderLayout.WEST);
        panel.add(form, BorderLayout.CENTER);

        btnSimpanProfil = tombol("Simpan Perubahan", warnaTombol);
        btnSimpanProfil.addActionListener(this::btnSimpanProfilActionPerformed);
        JButton btnTutup = tombol("Tutup", warnaHeader);
        btnTutup.addActionListener(e -> dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bawah.setBackground(latar);
        bawah.setBorder(new EmptyBorder(0, 0, 12, 0));
        bawah.add(btnSimpanProfil);
        bawah.add(btnTutup);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelFoto() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(latar);
        p.setBorder(new EmptyBorder(26, 24, 8, 0));

        lblFoto = new JLabel("Belum ada foto", JLabel.CENTER);
        lblFoto.setOpaque(true);
        lblFoto.setBackground(warnaField);
        lblFoto.setForeground(Tema.TEKS_SOFT);
        lblFoto.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFoto.setPreferredSize(new Dimension(150, 180));
        lblFoto.setBorder(BorderFactory.createLineBorder(Tema.GARIS));

        JButton btnPilih = tombol("Pilih Foto...", warnaTombol);
        btnPilih.setPreferredSize(new Dimension(150, 32));
        btnPilih.addActionListener(e -> pilihFoto());
        JButton btnHapus = tombol("Hapus Foto", warnaHeader);
        btnHapus.setPreferredSize(new Dimension(150, 32));
        btnHapus.addActionListener(e -> {
            fotoSaatIni = null;
            fotoDiubah = true;
            tampilkanFoto();
        });

        JPanel tombolFoto = new JPanel(new GridLayout(2, 1, 0, 6));
        tombolFoto.setBackground(latar);
        tombolFoto.add(btnPilih);
        tombolFoto.add(btnHapus);

        p.add(lblFoto, BorderLayout.CENTER);
        p.add(tombolFoto, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatTabPassword() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(latar);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(latar);
        form.setBorder(new EmptyBorder(20, 28, 8, 28));

        pwdLama = (JPasswordField) isian(new JPasswordField());
        pwdBaru = (JPasswordField) isian(new JPasswordField());
        pwdKonfirmasi = (JPasswordField) isian(new JPasswordField());

        baris(form, 0, "Password Lama", pwdLama);
        baris(form, 1, "Password Baru", pwdBaru);
        baris(form, 2, "Konfirmasi Password", pwdKonfirmasi);

        chkTampil = new JCheckBox("Tampilkan password");
        chkTampil.setBackground(latar);
        chkTampil.setForeground(Tema.TEKS);
        chkTampil.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkTampil.addActionListener(e -> {
            char echo = chkTampil.isSelected() ? (char) 0 : '•';
            pwdLama.setEchoChar(echo);
            pwdBaru.setEchoChar(echo);
            pwdKonfirmasi.setEchoChar(echo);
        });
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        form.add(chkTampil, gbc);

        JLabel aturan = new JLabel("Minimal " + ProfilValidator.PASSWORD_MIN
                + " karakter, harus ada huruf dan angka.");
        aturan.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        aturan.setForeground(Tema.TEKS_SOFT);
        gbc.gridy = 4;
        gbc.insets = new Insets(8, 0, 0, 0);
        form.add(aturan, gbc);

        panel.add(form, BorderLayout.CENTER);

        btnGantiPassword = tombol("Ganti Password", warnaTombol);
        btnGantiPassword.addActionListener(this::btnGantiPasswordActionPerformed);
        JButton btnTutup = tombol("Tutup", warnaHeader);
        btnTutup.addActionListener(e -> dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bawah.setBackground(latar);
        bawah.setBorder(new EmptyBorder(0, 0, 12, 0));
        bawah.add(btnGantiPassword);
        bawah.add(btnTutup);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private void baris(JPanel panel, int y, String teks, Component isi) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = y;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 0, 6, 14);

        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(Tema.TEKS);
        gbc.gridx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        panel.add(isi, gbc);
    }

    private JTextField isian(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(warnaField);
        f.setForeground(Tema.TEKS);
        f.setPreferredSize(new Dimension(260, 30));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                new EmptyBorder(2, 8, 2, 8)));
        return f;
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(warna);
        b.setForeground(Tema.TEKS);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(160, 36));
        return b;
    }

    // ===================== DATA =====================

    private void isiForm() {
        try {
            userDAO.muatProfil(user);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat profil: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        txtUsername.setText(user.getUsername());
        txtRole.setText(user.getRole());
        txtStatus.setText(user.isAktif() ? "AKTIF" : "NONAKTIF");
        try {
            fotoSaatIni = userDAO.muatFoto(user.getIdUser());
        } catch (SQLException ex) {
            fotoSaatIni = null;
        }
        fotoDiubah = false;
        tampilkanFoto();
        txtNama.setText(user.getNamaLengkap());
        txtEmail.setText(user.getEmail());
        txtNoHp.setText(user.getNoHp());
    }

    // ===================== FOTO PROFIL =====================

    private static final long BATAS_FOTO_BYTE = 2L * 1024 * 1024;   // 2 MB
    private static final int SISI_MAKS_PX = 400;

    private void tampilkanFoto() {
        if (fotoSaatIni == null) {
            lblFoto.setIcon(null);
            lblFoto.setText("Belum ada foto");
            return;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(fotoSaatIni));
            if (img == null) {
                throw new IOException("bukan gambar");
            }
            double skala = Math.min(150.0 / img.getWidth(), 180.0 / img.getHeight());
            int w = Math.max(1, (int) (img.getWidth() * skala));
            int h = Math.max(1, (int) (img.getHeight() * skala));
            lblFoto.setText("");
            lblFoto.setIcon(new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
        } catch (IOException ex) {
            lblFoto.setIcon(null);
            lblFoto.setText("Foto rusak");
        }
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file.length() > BATAS_FOTO_BYTE) {
            JOptionPane.showMessageDialog(this,
                    "Ukuran foto maksimal 2 MB.", "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            BufferedImage asli = ImageIO.read(file);
            if (asli == null) {
                JOptionPane.showMessageDialog(this,
                        "File yang dipilih bukan gambar yang valid (pakai JPG atau PNG).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // kecilkan kalau terlalu besar, simpan sebagai PNG
            double skala = Math.min(1.0,
                    (double) SISI_MAKS_PX / Math.max(asli.getWidth(), asli.getHeight()));
            int w = Math.max(1, (int) (asli.getWidth() * skala));
            int h = Math.max(1, (int) (asli.getHeight() * skala));
            BufferedImage kecil = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = kecil.createGraphics();
            g.drawImage(asli.getScaledInstance(w, h, Image.SCALE_SMOOTH), 0, 0, null);
            g.dispose();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(kecil, "png", out);
            fotoSaatIni = out.toByteArray();
            fotoDiubah = true;
            tampilkanFoto();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal membaca foto: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== EVENT =====================

    private void btnSimpanProfilActionPerformed(java.awt.event.ActionEvent evt) {
        if (user == null) {
            return;
        }
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = ProfilValidator.bersihkanNoHp(txtNoHp.getText());

        String error = ProfilValidator.cekProfil(nama, email, noHp);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            if (userDAO.simpanProfil(user.getIdUser(), nama, email, noHp,
                    fotoDiubah, fotoSaatIni)) {
                // samakan data di session supaya dashboard ikut berubah
                user.setNamaLengkap(nama);
                user.setEmail(email);
                user.setNoHp(noHp);
                txtNoHp.setText(noHp);
                fotoDiubah = false;
                if (setelahSimpan != null) {
                    setelahSimpan.run();
                }
                JOptionPane.showMessageDialog(this, "Profil berhasil disimpan.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Profil tidak tersimpan. Akun tidak ditemukan.",
                        "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan profil: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void btnGantiPasswordActionPerformed(java.awt.event.ActionEvent evt) {
        if (user == null) {
            return;
        }
        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konfirmasi = pwdKonfirmasi.getPassword();

        try {
            String error = ProfilValidator.cekPasswordBaru(lama, baru, konfirmasi);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error,
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            boolean berhasil = userDAO.gantiPassword(user.getIdUser(), lama, baru);

            if (!berhasil) {
                JOptionPane.showMessageDialog(this,
                        "Password lama salah.",
                        "Gagal", JOptionPane.WARNING_MESSAGE);
                pwdLama.setText("");
                pwdLama.requestFocus();
                return;
            }

            pwdLama.setText("");
            pwdBaru.setText("");
            pwdKonfirmasi.setText("");
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diganti.\n"
                    + "Gunakan password baru saat login berikutnya.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengganti password: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
            setCursor(Cursor.getDefaultCursor());
        }
    }
}
