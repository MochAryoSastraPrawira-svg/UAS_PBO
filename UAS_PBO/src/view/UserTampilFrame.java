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

/**
 * UserTampilFrame
 * ----------------------------------------------------
 * Menampilkan seluruh data users dalam JTable, lengkap
 * dengan fitur pencarian, tambah, edit, hapus dan refresh.
 */
public class UserTampilFrame extends JFrame {

    private JTable tabelUser;
    private DefaultTableModel model;
    private JTextField txtCari;

    public UserTampilFrame() {
        initComponents();
        muatData("");
    }

    private void initComponents() {
        setTitle("Data Users");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBackground(Color.WHITE);
        panelUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(panelUtama);

        // ---- Panel Atas: Judul + Pencarian ----
        JPanel panelAtas = new JPanel(new BorderLayout());
        JLabel lblJudul = new JLabel("Data Users");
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

        // ---- Tabel ----
        model = new DefaultTableModel(
                new Object[]{"ID", "Nama", "Username", "Password", "Role"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelUser = new JTable(model);
        tabelUser.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(tabelUser);
        panelUtama.add(scroll, BorderLayout.CENTER);

        // ---- Panel Bawah: Tombol Aksi ----
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnTambah = new JButton("Tambah");
        btnTambah.addActionListener(e -> {
            UserTambahFrame frm = new UserTambahFrame(this);
            frm.setVisible(true);
        });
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
     * Mengambil data users dari database (opsional dengan filter
     * pencarian berdasarkan nama atau id_user) dan menampilkannya
     * pada JTable.
     */
    public void muatData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT id_user, nama, username, password, role FROM users "
                + "WHERE nama LIKE ? OR id_user LIKE ? ORDER BY id_user";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String cari = "%" + keyword + "%";
            ps.setString(1, cari);
            ps.setString(2, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id_user"),
                        rs.getString("nama"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    });
                }
            }
        } catch (SQLException | NullPointerException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengambil data users: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editData() {
        int baris = tabelUser.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu data pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(baris, 0);
        String nama = model.getValueAt(baris, 1).toString();
        String username = model.getValueAt(baris, 2).toString();
        String password = model.getValueAt(baris, 3).toString();
        String role = model.getValueAt(baris, 4).toString();

        UserTambahFrame frm = new UserTambahFrame(this,
                new model.User(id, nama, username, password, role));
        frm.setVisible(true);
    }

    private void hapusData() {
        int baris = tabelUser.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih salah satu data pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(baris, 0);
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data user ini?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM users WHERE id_user = ?";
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
