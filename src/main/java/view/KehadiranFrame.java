package view;

import util.Tema;
import dao.KehadiranDAO;
import dao.PendaftaranDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import model.PendaftaranInfo;
import util.KehadiranValidator;

/**
 * Modul Kehadiran - UAS III.
 * Mencatat kehadiran peserta pada setiap pertemuan kelas.
 * Form tidak berisi SQL: semuanya lewat KehadiranDAO dan PendaftaranDAO.
 */
public class KehadiranFrame extends JFrame {

    private final Color warnaHeader = Tema.LAVENDER;
    private final Color warnaTombol = Tema.MINT;
    private final Color warnaField = Tema.FIELD;
    private final Color latar = Tema.LATAR;

    private final KehadiranDAO dao = new KehadiranDAO();
    private final PendaftaranDAO pendaftaranDAO = new PendaftaranDAO();

    private JComboBox<ItemPendaftaran> cmbPendaftaran;
    private JSpinner spnPertemuan;
    private JTextField txtTanggal;
    private JComboBox<String> cmbStatus;
    private JTextField txtKeterangan;
    private JTextField txtCari;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JTable tblKehadiran;

    private List<Kehadiran> dataSaatIni = new ArrayList<>();
    private int selectedId = -1;   // -1 = tidak ada baris yang dipilih

    /** Pilihan di combo box: id pendaftaran + teks yang tampil. */
    private static class ItemPendaftaran {

        final int id;
        final String label;

        ItemPendaftaran(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public KehadiranFrame() {
        setTitle("Modul Kehadiran - SIKURSUS");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        buatTampilan();
        configureTable();
        loadPendaftaran();
        resetForm();
        loadTable();
        pack();
        setLocationRelativeTo(null);
    }

    // ===================== TAMPILAN =====================

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(latar);

        JLabel judul = new JLabel("MODUL KEHADIRAN", JLabel.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Tema.TEKS);
        judul.setOpaque(true);
        judul.setBackground(warnaHeader);
        judul.setBorder(new EmptyBorder(16, 10, 16, 10));
        utama.add(judul, BorderLayout.NORTH);

        // ---------- FORM ----------
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(latar);
        form.setBorder(new EmptyBorder(14, 20, 4, 20));

        cmbPendaftaran = new JComboBox<>();
        gayaCombo(cmbPendaftaran);
        spnPertemuan = new JSpinner(new SpinnerNumberModel(
                KehadiranValidator.PERTEMUAN_MIN,
                KehadiranValidator.PERTEMUAN_MIN,
                KehadiranValidator.PERTEMUAN_MAKS, 1));
        spnPertemuan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spnPertemuan.setPreferredSize(new Dimension(90, 30));
        txtTanggal = isian();
        cmbStatus = new JComboBox<>(KehadiranValidator.STATUS);
        gayaCombo(cmbStatus);
        txtKeterangan = isian();

        baris(form, 0, "Peserta / Pendaftaran *", cmbPendaftaran);
        baris(form, 1, "Pertemuan ke- *", spnPertemuan);
        baris(form, 2, "Tanggal * (yyyy-MM-dd)", txtTanggal);
        baris(form, 3, "Status *", cmbStatus);
        baris(form, 4, "Keterangan", txtKeterangan);

        btnSimpan = tombol("Simpan", warnaTombol);
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        btnUbah = tombol("Ubah", warnaTombol);
        btnUbah.addActionListener(this::btnUbahActionPerformed);
        btnHapus = tombol("Hapus", Tema.PINK);
        btnHapus.addActionListener(this::btnHapusActionPerformed);
        btnReset = tombol("Reset", warnaHeader);
        btnReset.addActionListener(e -> {
            resetForm();
            txtCari.setText("");
            loadTable();
        });

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panelTombol.setBackground(latar);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(latar);
        atas.add(form, BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        // ---------- PENCARIAN + TABEL ----------
        JLabel lblCari = new JLabel("Cari NIM / Nama / Kelas / Status");
        lblCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCari.setForeground(Tema.TEKS);
        txtCari = isian();
        txtCari.setPreferredSize(new Dimension(240, 30));
        txtCari.addActionListener(this::btnCariActionPerformed);
        JButton btnCari = tombol("Cari", warnaTombol);
        btnCari.setPreferredSize(new Dimension(90, 30));
        btnCari.addActionListener(this::btnCariActionPerformed);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelCari.setBackground(latar);
        panelCari.add(lblCari);
        panelCari.add(txtCari);
        panelCari.add(btnCari);

        tblKehadiran = new JTable();
        tblKehadiran.setRowHeight(24);
        tblKehadiran.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblKehadiran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblKehadiran.getTableHeader().setBackground(warnaHeader);
        tblKehadiran.getTableHeader().setForeground(Tema.TEKS);
        tblKehadiran.setSelectionBackground(Tema.KUNING);
        tblKehadiran.setSelectionForeground(Tema.TEKS);

        JScrollPane scroll = new JScrollPane(tblKehadiran);
        scroll.setPreferredSize(new Dimension(840, 230));
        scroll.setBorder(BorderFactory.createLineBorder(Tema.GARIS));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(latar);
        bawah.setBorder(new EmptyBorder(0, 20, 16, 20));
        bawah.add(panelCari, BorderLayout.NORTH);
        bawah.add(scroll, BorderLayout.CENTER);

        utama.add(atas, BorderLayout.CENTER);
        utama.add(bawah, BorderLayout.SOUTH);
        setContentPane(utama);
    }

    private void baris(JPanel panel, int y, String teks, Component isi) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = y;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 0, 5, 14);

        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(Tema.TEKS);
        gbc.gridx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = (isi instanceof JSpinner) ? GridBagConstraints.NONE
                : GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        panel.add(isi, gbc);
    }

    private JTextField isian() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(warnaField);
        f.setForeground(Tema.TEKS);
        f.setPreferredSize(new Dimension(420, 30));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                new EmptyBorder(2, 8, 2, 8)));
        return f;
    }

    private void gayaCombo(JComboBox<?> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBackground(warnaField);
        c.setForeground(Tema.TEKS);
        c.setPreferredSize(new Dimension(420, 30));
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(warna);
        b.setForeground(Tema.TEKS);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110, 34));
        return b;
    }

    // ===================== DATA =====================

    private void configureTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "NIM", "Nama Peserta", "Kelas",
                    "Pertemuan", "Tanggal", "Status", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKehadiran.setModel(model);
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblKehadiran.getColumnModel().getColumn(4).setPreferredWidth(80);
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris(tblKehadiran.getSelectedRow());
            }
        });
    }

    private void loadPendaftaran() {
        cmbPendaftaran.removeAllItems();
        cmbPendaftaran.addItem(new ItemPendaftaran(0, "-- Pilih peserta / pendaftaran --"));
        try {
            for (PendaftaranInfo p : pendaftaranDAO.findAll()) {
                if ("BATAL".equals(p.getStatus())) {
                    continue;
                }
                cmbPendaftaran.addItem(new ItemPendaftaran(p.getIdPendaftaran(),
                        p.getNim() + " - " + p.getNamaPeserta()
                        + " (" + p.getNamaKelas() + ")"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pendaftaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillTable(List<Kehadiran> data) {
        dataSaatIni = data;
        DefaultTableModel model = (DefaultTableModel) tblKehadiran.getModel();
        model.setRowCount(0);
        for (Kehadiran k : data) {
            model.addRow(new Object[]{
                k.getIdKehadiran(), k.getNim(), k.getNamaPeserta(),
                k.getNamaKelas(), k.getPertemuan(), k.getTanggal(),
                k.getStatus(), k.getKeterangan()
            });
        }
    }

    private void loadTable() {
        try {
            fillTable(dao.findAll());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data kehadiran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void isiFormDariBaris(int row) {
        if (row < 0 || row >= dataSaatIni.size()) {
            return;
        }
        Kehadiran k = dataSaatIni.get(row);
        selectedId = k.getIdKehadiran();
        pilihPendaftaran(k.getIdPendaftaran());
        spnPertemuan.setValue(k.getPertemuan());
        txtTanggal.setText(String.valueOf(k.getTanggal()));
        cmbStatus.setSelectedItem(k.getStatus());
        txtKeterangan.setText(k.getKeterangan());
    }

    private void pilihPendaftaran(int idPendaftaran) {
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).id == idPendaftaran) {
                cmbPendaftaran.setSelectedIndex(i);
                return;
            }
        }
        cmbPendaftaran.setSelectedIndex(0);
    }

    private void resetForm() {
        selectedId = -1;
        tblKehadiran.clearSelection();
        cmbPendaftaran.setSelectedIndex(0);
        spnPertemuan.setValue(KehadiranValidator.PERTEMUAN_MIN);
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
    }

    /** Membaca form menjadi object Kehadiran, atau null kalau ada input salah. */
    private Kehadiran bacaForm() {
        ItemPendaftaran item = (ItemPendaftaran) cmbPendaftaran.getSelectedItem();
        int idPendaftaran = item == null ? 0 : item.id;
        int pertemuan = ((Number) spnPertemuan.getValue()).intValue();
        String tanggal = txtTanggal.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();
        String keterangan = txtKeterangan.getText().trim();

        String error = KehadiranValidator.cek(
                idPendaftaran, pertemuan, tanggal, status, keterangan);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Kehadiran(idPendaftaran, pertemuan,
                KehadiranValidator.parseTanggal(tanggal), status, keterangan);
    }

    private void tampilkanErrorSql(String aksi, SQLException ex) {
        if (ex.getErrorCode() == KehadiranDAO.ERROR_DUPLIKAT) {
            JOptionPane.showMessageDialog(this,
                    "Kehadiran peserta ini untuk pertemuan tersebut sudah tercatat.\n"
                    + "Pilih barisnya di tabel lalu klik Ubah kalau ingin mengoreksi.",
                    "Data Kembar", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal " + aksi + ": " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== EVENT =====================

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        Kehadiran k = bacaForm();
        if (k == null) {
            return;
        }
        try {
            if (dao.insert(k)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil disimpan.");
                resetForm();
                loadTable();
            }
        } catch (SQLException ex) {
            tampilkanErrorSql("menyimpan kehadiran", ex);
        }
    }

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris di tabel yang mau diubah.");
            return;
        }
        Kehadiran k = bacaForm();
        if (k == null) {
            return;
        }
        k.setIdKehadiran(selectedId);
        try {
            if (dao.update(k)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil diubah.");
                resetForm();
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Data tidak berubah. Baris mungkin sudah dihapus.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            tampilkanErrorSql("mengubah kehadiran", ex);
        }
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris di tabel yang mau dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus data kehadiran ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil dihapus.");
                resetForm();
                loadTable();
            }
        } catch (SQLException ex) {
            tampilkanErrorSql("menghapus kehadiran", ex);
        }
    }

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {
        String keyword = txtCari.getText().trim();
        try {
            fillTable(keyword.isEmpty() ? dao.findAll() : dao.search(keyword));
            selectedId = -1;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pencarian gagal: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
