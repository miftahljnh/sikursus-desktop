package view;

import dao.PembayaranDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;
import model.PendaftaranOption;
import report.ReportService;

/**
 * Halaman Transaksi > Pembayaran.
 * UAS II: pilih satu baris pada JTable lalu klik "Cetak Kuitansi" -> id_pembayaran
 * dikirim ke JasperReports sebagai parameter P_ID_PEMBAYARAN.
 */
public class PembayaranFrame extends JFrame {

    private static final Color PINK_HEADER = new Color(0xE9, 0x4B, 0x9A);
    private static final Color BIRU_JUDUL = new Color(0x1E, 0x5F, 0xC8);
    private static final Color HIJAU = new Color(0x22, 0xB0, 0x6B);

    private static final String[] KOLOM = {
        "ID", "Pendaftaran", "Peserta", "Kelas", "Tanggal", "Nominal", "Metode", "Status"
    };

    // ===== komponen form =====
    private final JComboBox<PendaftaranOption> cbPendaftar = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtNominal = new JTextField();
    private final JComboBox<String> cbMetode =
            new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JComboBox<String> cbStatus =
            new JComboBox<>(new String[]{"MENUNGGU", "LUNAS", "BATAL"});

    private final ColorButton btnSimpan = new ColorButton("Simpan", new Color(0x1E, 0x90, 0xFF));
    private final ColorButton btnUbah = new ColorButton("Ubah", new Color(0x00, 0x5C, 0xC8));
    private final ColorButton btnHapus = new ColorButton("Hapus", new Color(0xE5, 0x4B, 0x4B));
    private final ColorButton btnReset = new ColorButton("Reset", new Color(0x6C, 0x84, 0xA8));
    private final ColorButton btnCetakSemua = new ColorButton("Cetak Semua", HIJAU);
    private final ColorButton btnCetakKuitansi = new ColorButton("Cetak Kuitansi", HIJAU);

    // ===== pencarian, periode & tabel =====
    private final JTextField txtCari = new JTextField();
    private final ColorButton btnCari = new ColorButton("Cari", new Color(0x00, 0x8C, 0xD8));
    private final JTextField txtAwal = new JTextField(LocalDate.now().toString(), 9);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 9);
    private final ColorButton btnCetakPeriode = new ColorButton("Cetak Periode", HIJAU);

    private final DefaultTableModel tableModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPembayaran = new JTable(tableModel);

    // ===== state =====
    private final PembayaranDAO dao = new PembayaranDAO();
    private int selectedId = -1;

    public PembayaranFrame() {
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        configureTable();
        loadPendaftar();
        loadTable();
        clearForm();

        setSize(1000, 720);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  GUI
    // =====================================================================
    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(new Color(0xF4, 0xF7, 0xFC));

        JLabel judul = new JLabel("Transaksi Pembayaran", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));
        judul.setForeground(Color.WHITE);
        judul.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PINK_HEADER);
        header.add(judul, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        body.add(buildFormPanel(), BorderLayout.NORTH);
        body.add(buildTablePanel(), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);

        btnSimpan.addActionListener(e -> btnSimpanActionPerformed());
        btnUbah.addActionListener(e -> btnUbahActionPerformed());
        btnHapus.addActionListener(e -> btnHapusActionPerformed());
        btnReset.addActionListener(e -> btnResetActionPerformed());
        btnCetakSemua.addActionListener(e -> btnCetakSemuaActionPerformed());
        btnCetakKuitansi.addActionListener(e -> btnCetakKuitansiActionPerformed());
        btnCetakPeriode.addActionListener(e -> btnCetakPeriodeActionPerformed());
        btnCari.addActionListener(e -> btnCariActionPerformed());
        txtCari.addActionListener(e -> btnCariActionPerformed());
        tblPembayaran.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPembayaranMouseClicked();
            }
        });
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(titled("Form Pembayaran"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 10, 5, 10);
        c.anchor = GridBagConstraints.WEST;

        addRow(p, c, 0, "Pendaftar", cbPendaftar);
        addRow(p, c, 1, "Tanggal Bayar (yyyy-MM-dd)", txtTanggal);
        addRow(p, c, 2, "Nominal", txtNominal);
        addRow(p, c, 3, "Metode", cbMetode);
        addRow(p, c, 4, "Status", cbStatus);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        tombol.setOpaque(false);
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tombol.add(btnCetakSemua);
        tombol.add(btnCetakKuitansi);

        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(tombol, c);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(titled("Data Pembayaran"));

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cari.setOpaque(false);
        txtCari.setPreferredSize(new Dimension(220, 28));
        txtAwal.setPreferredSize(new Dimension(105, 28));
        txtAkhir.setPreferredSize(new Dimension(105, 28));
        cari.add(boldLabel("Cari"));
        cari.add(txtCari);
        cari.add(btnCari);
        cari.add(boldLabel("Awal"));
        cari.add(txtAwal);
        cari.add(boldLabel("Akhir"));
        cari.add(txtAkhir);
        cari.add(btnCetakPeriode);

        p.add(cari, BorderLayout.NORTH);
        p.add(new JScrollPane(tblPembayaran), BorderLayout.CENTER);
        return p;
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridy = row;

        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel l = boldLabel(label);
        l.setPreferredSize(new Dimension(200, 26));
        p.add(l, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        field.setPreferredSize(new Dimension(300, 28));
        p.add(field, c);
    }

    private JLabel boldLabel(String text) {
        return new JLabel(text);
    }

    private TitledBorder titled(String text) {
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xCC, 0xD6, 0xE4)), text);
        b.setTitleFont(b.getTitleFont().deriveFont(Font.BOLD, 13f));
        b.setTitleColor(BIRU_JUDUL);
        return b;
    }

    private void configureTable() {
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setRowHeight(24);
        tblPembayaran.setFillsViewportHeight(true);
        tblPembayaran.getTableHeader().setFont(
                tblPembayaran.getTableHeader().getFont().deriveFont(Font.BOLD));
        tblPembayaran.setAutoCreateRowSorter(true);
        tblPembayaran.getTableHeader().setReorderingAllowed(false);
        tblPembayaran.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblPembayaran.getColumnModel().getColumn(1).setPreferredWidth(90);
        tblPembayaran.getColumnModel().getColumn(2).setPreferredWidth(170);
    }

    // =====================================================================
    //  Data
    // =====================================================================
    private void loadPendaftar() {
        try {
            cbPendaftar.removeAllItems();
            for (PendaftaranOption o : dao.findPendaftaranOptions()) {
                cbPendaftar.addItem(o);
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data pendaftar: ", ex);
        }
    }

    private void loadTable() {
        try {
            fillTable(dao.findAll());
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data pembayaran: ", ex);
        }
    }

    private void fillTable(List<Pembayaran> data) {
        tableModel.setRowCount(0);
        for (Pembayaran b : data) {
            tableModel.addRow(new Object[]{
                b.getIdPembayaran(),
                b.getIdPendaftaran(),
                b.getNamaPeserta(),
                b.getNamaKelas(),
                b.getTanggalBayar(),
                b.getNominal(),
                b.getMetode(),
                b.getStatus()
            });
        }
    }

    private void clearForm() {
        selectedId = -1;
        if (cbPendaftar.getItemCount() > 0) {
            cbPendaftar.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cbMetode.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        tblPembayaran.clearSelection();
    }

    private Pembayaran getFormData() {
        Pembayaran b = new Pembayaran();
        b.setIdPembayaran(selectedId);
        b.setIdPendaftaran(((PendaftaranOption) cbPendaftar.getSelectedItem()).getIdPendaftaran());
        b.setTanggalBayar(Date.valueOf(txtTanggal.getText().trim()));
        b.setNominal(new BigDecimal(txtNominal.getText().trim()));
        b.setMetode((String) cbMetode.getSelectedItem());
        b.setStatus((String) cbStatus.getSelectedItem());
        return b;
    }

    // Validasi input; mengembalikan false (dan menampilkan pesan) jika tidak valid
    private boolean validateForm() {
        if (cbPendaftar.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih pendaftar terlebih dahulu.");
            return false;
        }
        try {
            Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal salah! Gunakan yyyy-MM-dd (contoh: 2026-12-08).");
            txtTanggal.requestFocus();
            return false;
        }
        try {
            if (new BigDecimal(txtNominal.getText().trim()).signum() <= 0) {
                JOptionPane.showMessageDialog(this, "Nominal harus lebih besar dari 0.");
                txtNominal.requestFocus();
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka (contoh: 500000).");
            txtNominal.requestFocus();
            return false;
        }
        return true;
    }

    // Klik baris tabel -> isi form
    private void tblPembayaranMouseClicked() {
        int baris = tblPembayaran.getSelectedRow();
        if (baris < 0) {
            return;
        }
        int r = tblPembayaran.convertRowIndexToModel(baris);
        selectedId = (Integer) tableModel.getValueAt(r, 0);
        int idPendaftaran = (Integer) tableModel.getValueAt(r, 1);
        for (int i = 0; i < cbPendaftar.getItemCount(); i++) {
            if (cbPendaftar.getItemAt(i).getIdPendaftaran() == idPendaftaran) {
                cbPendaftar.setSelectedIndex(i);
                break;
            }
        }
        txtTanggal.setText(String.valueOf(tableModel.getValueAt(r, 4)));
        txtNominal.setText(String.valueOf(tableModel.getValueAt(r, 5)));
        cbMetode.setSelectedItem(tableModel.getValueAt(r, 6));
        cbStatus.setSelectedItem(tableModel.getValueAt(r, 7));
    }

    // =====================================================================
    //  Aksi tombol
    // =====================================================================
    private void btnSimpanActionPerformed() {
        if (!validateForm()) {
            return;
        }
        try {
            if (dao.insert(getFormData())) {
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil disimpan.");
                refreshData();
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan data: ", ex);
        }
    }

    private void btnUbahActionPerformed() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pembayaran yang akan diubah.");
            return;
        }
        if (!validateForm()) {
            return;
        }
        try {
            if (dao.update(getFormData())) {
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil diubah.");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan atau tidak berubah.");
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah data: ", ex);
        }
    }

    private void btnHapusActionPerformed() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pembayaran yang akan dihapus.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus pembayaran ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil dihapus.");
                refreshData();
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus data: ", ex);
        }
    }

    private void btnResetActionPerformed() {
        txtCari.setText("");
        loadTable();
        clearForm();
    }

    private void btnCariActionPerformed() {
        String keyword = txtCari.getText().trim();
        try {
            fillTable(keyword.isEmpty() ? dao.findAll() : dao.search(keyword));
        } catch (SQLException ex) {
            tampilkanError("Pencarian gagal: ", ex);
        }
    }

    // UAS II: pilih baris -> ambil id_pembayaran -> kirim ke JasperReports -> tampilkan kuitansi
    private void btnCetakKuitansiActionPerformed() {
        int baris = tblPembayaran.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu pembayaran pada tabel terlebih dahulu.",
                    "Cetak Kuitansi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idPembayaran = (Integer) tableModel.getValueAt(
                tblPembayaran.convertRowIndexToModel(baris), 0);
        ReportService.cetakKuitansi(idPembayaran);
    }

    // Laporan semua pembayaran (rentang tanggal sangat lebar)
    private void btnCetakSemuaActionPerformed() {
        ReportService.cetakPembayaran(Date.valueOf("2000-01-01"), Date.valueOf("2099-12-31"));
    }

    // Laporan pembayaran pada rentang tanggal Awal - Akhir
    private void btnCetakPeriodeActionPerformed() {
        try {
            Date awal = Date.valueOf(txtAwal.getText().trim());
            Date akhir = Date.valueOf(txtAkhir.getText().trim());
            if (awal.after(akhir)) {
                JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh setelah tanggal akhir!");
                return;
            }
            ReportService.cetakPembayaran(awal, akhir);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal salah! Gunakan yyyy-MM-dd (contoh: 2026-11-01).");
        }
    }

    private void refreshData() {
        txtCari.setText("");
        loadTable();
        clearForm();
    }

    private void tampilkanError(String pesan, SQLException ex) {
        JOptionPane.showMessageDialog(this, pesan + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================================
    //  Tombol berwarna (tampil sama di semua Look & Feel)
    // =====================================================================
    private static class ColorButton extends JButton {
        private final Color warna;

        ColorButton(String text, Color warna) {
            super(text);
            this.warna = warna;
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 12f));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(text.length() > 8 ? 140 : text.length() > 4 ? 120 : 110, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = isEnabled() ? warna : blend(warna, Color.WHITE, 0.55f);
            if (getModel().isPressed() && isEnabled()) {
                base = base.darker();
            } else if (getModel().isRollover() && isEnabled()) {
                base = blend(base, Color.WHITE, 0.15f);
            }
            g2.setPaint(new GradientPaint(0, 0, blend(base, Color.WHITE, 0.18f), 0, getHeight(), base));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(base.darker());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color(
                    Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                    Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                    Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
        }
    }
}
