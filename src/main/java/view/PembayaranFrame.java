package view;

import util.Tema;
import dao.PembayaranDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.PembayaranInfo;
import report.ReportService;

/**
 * Halaman Pembayaran - UAS II (Cetak Kuitansi).
 * Kolom pertama JTable (indeks 0) = id_pembayaran, dipakai sebagai
 * parameter report P_ID_PEMBAYARAN. Form tidak berisi SQL maupun kode Jasper.
 */
public class PembayaranFrame extends JFrame {

    private final Color warnaHeader = Tema.LAVENDER;
    private final Color warnaTombol = Tema.MINT;
    private final Color warnaField = Tema.FIELD;
    private final Color latar = Tema.LATAR;

    private final PembayaranDAO dao = new PembayaranDAO();
    private final DecimalFormat rupiah = new DecimalFormat("#,##0",
            new DecimalFormatSymbols(new Locale("id", "ID")));

    private JTextField txtCari;
    private JButton btnCari;
    private JButton btnReset;
    private JButton btnCetakKuitansi;
    private JTable tblPembayaran;

    public PembayaranFrame() {
        setTitle("Data Pembayaran - SIKURSUS");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        buatTampilan();
        configureTable();
        loadTable();
        pack();
        setLocationRelativeTo(null);
    }

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(latar);

        JLabel judul = new JLabel("DATA PEMBAYARAN", JLabel.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Tema.TEKS);
        judul.setOpaque(true);
        judul.setBackground(warnaHeader);
        judul.setBorder(new EmptyBorder(16, 10, 16, 10));
        utama.add(judul, BorderLayout.NORTH);

        // BARIS PENCARIAN
        JLabel lblCari = new JLabel("Cari NIM / Nama / Kursus / Kelas / Metode");
        lblCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCari.setForeground(Tema.TEKS);

        txtCari = new JTextField();
        txtCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCari.setBackground(warnaField);
        txtCari.setForeground(Tema.TEKS);
        txtCari.setPreferredSize(new Dimension(280, 30));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                new EmptyBorder(2, 8, 2, 8)));
        txtCari.addActionListener(this::btnCariActionPerformed);

        btnCari = buatTombol("Cari", warnaTombol);
        btnCari.addActionListener(this::btnCariActionPerformed);

        btnReset = buatTombol("Reset", warnaHeader);
        btnReset.addActionListener(this::btnResetActionPerformed);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelCari.setBackground(latar);
        panelCari.setBorder(new EmptyBorder(8, 12, 0, 12));
        panelCari.add(lblCari);
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnReset);

        // TABEL
        tblPembayaran = new JTable();
        tblPembayaran.setRowHeight(24);
        tblPembayaran.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPembayaran.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPembayaran.getTableHeader().setBackground(warnaHeader);
        tblPembayaran.getTableHeader().setForeground(Tema.TEKS);
        tblPembayaran.setSelectionBackground(Tema.KUNING);
        tblPembayaran.setSelectionForeground(Tema.TEKS);

        JScrollPane scroll = new JScrollPane(tblPembayaran);
        scroll.setPreferredSize(new Dimension(900, 280));
        scroll.setBorder(BorderFactory.createLineBorder(Tema.GARIS));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBackground(latar);
        tengah.setBorder(new EmptyBorder(0, 12, 0, 12));
        tengah.add(panelCari, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);
        utama.add(tengah, BorderLayout.CENTER);

        // TOMBOL BAWAH
        btnCetakKuitansi = buatTombol("Cetak Kuitansi", warnaTombol);
        btnCetakKuitansi.setPreferredSize(new Dimension(160, 36));
        btnCetakKuitansi.addActionListener(this::btnCetakKuitansiActionPerformed);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        panelTombol.setBackground(latar);
        panelTombol.add(btnCetakKuitansi);
        utama.add(panelTombol, BorderLayout.SOUTH);

        setContentPane(utama);
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(warna);
        b.setForeground(Tema.TEKS);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(100, 32));
        return b;
    }

    // ===================== JTABLE =====================

    private void configureTable() {
        // Indeks kolom: 0 ID, 1 NIM, 2 Nama, 3 Kursus, 4 Kelas,
        // 5 Tanggal, 6 Nominal, 7 Metode, 8 Status
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID Pembayaran", "NIM", "Nama Peserta", "Kursus",
                    "Kelas", "Tanggal Bayar", "Nominal", "Metode", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPembayaran.setModel(model);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.getColumnModel().getColumn(0).setPreferredWidth(95);
    }

    private void fillTable(List<PembayaranInfo> data) {
        DefaultTableModel model = (DefaultTableModel) tblPembayaran.getModel();
        model.setRowCount(0);
        for (PembayaranInfo p : data) {
            model.addRow(new Object[]{
                p.getIdPembayaran(),
                p.getNim(),
                p.getNamaPeserta(),
                p.getNamaKursus(),
                p.getNamaKelas(),
                p.getTanggalBayar(),
                "Rp" + rupiah.format(p.getNominal()),
                p.getMetode(),
                p.getStatus()
            });
        }
    }

    private void loadTable() {
        try {
            fillTable(dao.findAll());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pembayaran: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== EVENT =====================

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {
        String keyword = txtCari.getText().trim();
        try {
            if (keyword.isEmpty()) {
                loadTable();
            } else {
                fillTable(dao.search(keyword));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pencarian gagal: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {
        txtCari.setText("");
        loadTable();
    }

    private void btnCetakKuitansiActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblPembayaran.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu pembayaran pada tabel terlebih dahulu.");
            return;
        }

        // kolom pertama (indeks 0) = id_pembayaran
        int idPembayaran = Integer.parseInt(
                tblPembayaran.getValueAt(row, 0).toString()
        );

        // bukti uji: ID di Output harus sama dengan baris yang dipilih.
        // Baris ini boleh dihapus setelah bukti screenshot diambil.
        System.out.println("ID pembayaran terpilih: " + idPembayaran);

        ReportService.cetakKuitansi(idPembayaran);
    }
}
