package view;

import config.Koneksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Kendaraan;

/**
 * KendaraanTampilFrame
 * ----------------------------------------------------
 * Menampilkan seluruh data kendaraan dalam JTable, lengkap
 * dengan fitur pencarian, tambah, edit, hapus dan refresh.
 */
public class KendaraanTampilFrame extends JFrame {

    private JTable tabelKendaraan;
    private DefaultTableModel model;
    private JTextField txtCari;

    public KendaraanTampilFrame() {
        initComponents();
        muatData("");
    }

    private void initComponents() {
        setTitle("Data Kendaraan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 500);
        setLocationRelativeTo(null);

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBackground(Color.WHITE);
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(panelUtama);

        JPanel panelAtas = new JPanel(new BorderLayout());
        JLabel lblJudul = new JLabel("Data Kendaraan");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelAtas.add(lblJudul, BorderLayout.WEST);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelCari.add(new JLabel("Cari (Nama/ID):"));
        txtCari = new JTextField(15);
        panelCari.add(txtCari);
        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatData(txtCari.getText().trim()));
        panelCari.add(btnCari);
        panelAtas.add(panelCari, BorderLayout.EAST);

        panelUtama.add(panelAtas, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{"ID", "Nama Pemilik", "No. Polisi", "Merk", "Tipe", "Tahun"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelKendaraan = new JTable(model);
        tabelKendaraan.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(tabelKendaraan);
        panelUtama.add(scroll, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnTambah = new JButton("Tambah");
        btnTambah.addActionListener(e -> new KendaraanTambahFrame(this).setVisible(true));
        panelTombol.add(btnTambah);

        JButton btnEdit = new JButton("Edit");
        btnEdit.addActionListener(e -> editData());
        panelTombol.add(btnEdit);

        JButton btnHapus = new JButton("Hapus");
        btnHapus.addActionListener(e -> hapusData());
        panelTombol.add(btnHapus);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            muatData("");
        });
        panelTombol.add(btnRefresh);

        JButton btnKembali = new JButton("Kembali ke Menu");
        btnKembali.addActionListener(e -> {
            new MenuUtama().setVisible(true);
            dispose();
        });
        panelTombol.add(btnKembali);

        panelUtama.add(panelTombol, BorderLayout.SOUTH);
    }

    /**
     * Mengambil data kendaraan dari database (opsional dengan filter
     * pencarian nama pemilik atau id_kendaraan).
     */
    public void muatData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT id_kendaraan, nama_pemilik, no_polisi, merk, tipe, tahun "
                + "FROM kendaraan WHERE nama_pemilik LIKE ? OR id_kendaraan LIKE ? "
                + "ORDER BY id_kendaraan";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String cari = "%" + keyword + "%";
            ps.setString(1, cari);
            ps.setString(2, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id_kendaraan"),
                        rs.getString("nama_pemilik"),
                        rs.getString("no_polisi"),
                        rs.getString("merk"),
                        rs.getString("tipe"),
                        rs.getInt("tahun")
                    });
                }
            }
        } catch (SQLException | NullPointerException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengambil data kendaraan: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editData() {
        int baris = tabelKendaraan.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu data pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kendaraan k = new Kendaraan(
                (int) model.getValueAt(baris, 0),
                model.getValueAt(baris, 1).toString(),
                model.getValueAt(baris, 2).toString(),
                model.getValueAt(baris, 3).toString(),
                model.getValueAt(baris, 4).toString(),
                (int) model.getValueAt(baris, 5)
        );

        new KendaraanTambahFrame(this, k).setVisible(true);
    }

    private void hapusData() {
        int baris = tabelKendaraan.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu data pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(baris, 0);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data kendaraan ini?\n"
                + "(Data servis terkait kendaraan ini juga akan terhapus)",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM kendaraan WHERE id_kendaraan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
            muatData("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghapus data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
