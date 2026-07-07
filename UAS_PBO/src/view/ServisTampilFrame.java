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
import model.Servis;

/**
 * ServisTampilFrame
 * ----------------------------------------------------
 * Menampilkan seluruh data servis (JOIN dengan kendaraan agar
 * mudah dibaca), lengkap dengan fitur pencarian, tambah, edit,
 * hapus dan refresh.
 */
public class ServisTampilFrame extends JFrame {

    private JTable tabelServis;
    private DefaultTableModel model;
    private JTextField txtCari;

    public ServisTampilFrame() {
        initComponents();
        muatData("");
    }

    private void initComponents() {
        setTitle("Data Servis");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 500);
        setLocationRelativeTo(null);

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBackground(Color.WHITE);
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(panelUtama);

        JPanel panelAtas = new JPanel(new BorderLayout());
        JLabel lblJudul = new JLabel("Data Servis");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelAtas.add(lblJudul, BorderLayout.WEST);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelCari.add(new JLabel("Cari (No.Polisi/ID Servis):"));
        txtCari = new JTextField(15);
        panelCari.add(txtCari);
        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatData(txtCari.getText().trim()));
        panelCari.add(btnCari);
        panelAtas.add(panelCari, BorderLayout.EAST);

        panelUtama.add(panelAtas, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{"ID Servis", "ID Kendaraan", "Kendaraan", "Tanggal", "Jenis Servis", "Biaya", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelServis = new JTable(model);
        tabelServis.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(tabelServis);
        panelUtama.add(scroll, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnTambah = new JButton("Tambah");
        btnTambah.addActionListener(e -> new ServisTambahFrame(this).setVisible(true));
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
     * Mengambil data servis (JOIN dengan kendaraan) dari database,
     * opsional dengan filter pencarian berdasarkan nomor polisi
     * atau id_servis.
     */
    public void muatData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT s.id_servis, s.id_kendaraan, k.no_polisi, k.merk, k.tipe, "
                + "s.tanggal_servis, s.jenis_servis, s.biaya, s.status_servis "
                + "FROM servis s "
                + "JOIN kendaraan k ON s.id_kendaraan = k.id_kendaraan "
                + "WHERE k.no_polisi LIKE ? OR s.id_servis LIKE ? "
                + "ORDER BY s.id_servis";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String cari = "%" + keyword + "%";
            ps.setString(1, cari);
            ps.setString(2, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String infoKendaraan = rs.getString("no_polisi") + " ("
                            + rs.getString("merk") + " " + rs.getString("tipe") + ")";
                    model.addRow(new Object[]{
                        rs.getInt("id_servis"),
                        rs.getInt("id_kendaraan"),
                        infoKendaraan,
                        rs.getDate("tanggal_servis"),
                        rs.getString("jenis_servis"),
                        rs.getDouble("biaya"),
                        rs.getString("status_servis")
                    });
                }
            }
        } catch (SQLException | NullPointerException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengambil data servis: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editData() {
        int baris = tabelServis.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu data pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Servis s = new Servis(
                (int) model.getValueAt(baris, 0),
                (int) model.getValueAt(baris, 1),
                model.getValueAt(baris, 3).toString(),
                model.getValueAt(baris, 4).toString(),
                (double) model.getValueAt(baris, 5),
                model.getValueAt(baris, 6).toString()
        );

        new ServisTambahFrame(this, s).setVisible(true);
    }

    private void hapusData() {
        int baris = tabelServis.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu data pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(baris, 0);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data servis ini?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM servis WHERE id_servis = ?";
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
