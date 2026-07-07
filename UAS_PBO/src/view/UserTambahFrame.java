package view;

import config.Koneksi;
import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.User;

/**
 * UserTambahFrame
 * ----------------------------------------------------
 * Form untuk menambah data user baru maupun mengedit data
 * user yang sudah ada. Mode form (TAMBAH/EDIT) ditentukan
 * otomatis dari constructor yang dipanggil.
 */
public class UserTambahFrame extends JFrame {

    private JTextField txtNama;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;

    private final UserTampilFrame parent;
    private final boolean modeEdit;
    private final User userLama; // hanya terisi jika mode edit

    /** Constructor untuk mode TAMBAH data baru. */
    public UserTambahFrame(UserTampilFrame parent) {
        this.parent = parent;
        this.modeEdit = false;
        this.userLama = null;
        initComponents();
        setTitle("Tambah Data User");
    }

    /** Constructor untuk mode EDIT data yang sudah ada. */
    public UserTambahFrame(UserTampilFrame parent, User userLama) {
        this.parent = parent;
        this.modeEdit = true;
        this.userLama = userLama;
        initComponents();
        setTitle("Edit Data User");
        isiFormDenganDataLama();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);
        setContentPane(panel);

        int y = 25;
        JLabel lblNama = new JLabel("Nama:");
        lblNama.setBounds(25, y, 100, 25);
        panel.add(lblNama);
        txtNama = new JTextField();
        txtNama.setBounds(140, y, 210, 25);
        panel.add(txtNama);

        y += 40;
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(25, y, 100, 25);
        panel.add(lblUsername);
        txtUsername = new JTextField();
        txtUsername.setBounds(140, y, 210, 25);
        panel.add(txtUsername);

        y += 40;
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(25, y, 100, 25);
        panel.add(lblPassword);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(140, y, 210, 25);
        panel.add(txtPassword);

        y += 40;
        JLabel lblRole = new JLabel("Role:");
        lblRole.setBounds(25, y, 100, 25);
        panel.add(lblRole);
        cmbRole = new JComboBox<>(new String[]{"admin", "kasir", "mekanik"});
        cmbRole.setBounds(140, y, 210, 25);
        panel.add(cmbRole);

        y += 60;
        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(25, y, 100, 35);
        btnSimpan.addActionListener(e -> simpanData());
        panel.add(btnSimpan);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(140, y, 100, 35);
        btnReset.addActionListener(e -> resetForm());
        panel.add(btnReset);

        JButton btnKembali = new JButton("Kembali");
        btnKembali.setBounds(250, y, 100, 35);
        btnKembali.addActionListener(e -> dispose());
        panel.add(btnKembali);
    }

    private void isiFormDenganDataLama() {
        txtNama.setText(userLama.getNama());
        txtUsername.setText(userLama.getUsername());
        txtPassword.setText(userLama.getPassword());
        cmbRole.setSelectedItem(userLama.getRole());
    }

    private void resetForm() {
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
    }

    /**
     * Validasi seluruh input form.
     * Mengembalikan pesan error, atau null jika semua valid.
     */
    private String validasi() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            return "Semua field wajib diisi!";
        }
        return null;
    }

    /**
     * Mengecek apakah username sudah digunakan oleh user lain.
     * Saat mode edit, id_user milik data yang sedang diedit
     * dikecualikan dari pengecekan.
     */
    private boolean usernameSudahAda(String username) throws SQLException {
        String sql = modeEdit
                ? "SELECT id_user FROM users WHERE username = ? AND id_user <> ?"
                : "SELECT id_user FROM users WHERE username = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (modeEdit) {
                ps.setInt(2, userLama.getIdUser());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void simpanData() {
        String pesanError = validasi();
        if (pesanError != null) {
            JOptionPane.showMessageDialog(this, pesanError, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String role = cmbRole.getSelectedItem().toString();

        try {
            if (usernameSudahAda(username)) {
                JOptionPane.showMessageDialog(this,
                        "Username \"" + username + "\" sudah digunakan, silakan gunakan username lain.",
                        "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (modeEdit) {
                updateData(nama, username, password, role);
            } else {
                insertData(nama, username, password, role);
            }

            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            parent.muatData("");
            dispose();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void insertData(String nama, String username, String password, String role) throws SQLException {
        String sql = "INSERT INTO users (nama, username, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.executeUpdate();
        }
    }

    private void updateData(String nama, String username, String password, String role) throws SQLException {
        String sql = "UPDATE users SET nama = ?, username = ?, password = ?, role = ? WHERE id_user = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setInt(5, userLama.getIdUser());
            ps.executeUpdate();
        }
    }
}
