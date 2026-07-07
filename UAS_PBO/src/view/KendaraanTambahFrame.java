package view;

import config.Koneksi;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Kendaraan;

/**
 * KendaraanTambahFrame
 * ----------------------------------------------------
 * Form untuk menambah data kendaraan baru maupun mengedit
 * data kendaraan yang sudah ada.
 */
public class KendaraanTambahFrame extends JFrame {

    private JTextField txtNamaPemilik;
    private JTextField txtNoPolisi;
    private JTextField txtMerk;
    private JTextField txtTipe;
    private JTextField txtTahun;

    private final KendaraanTampilFrame parent;
    private final boolean modeEdit;
    private final Kendaraan dataLama;

    /** Constructor untuk mode TAMBAH data baru. */
    public KendaraanTambahFrame(KendaraanTampilFrame parent) {
        this.parent = parent;
        this.modeEdit = false;
        this.dataLama = null;
        initComponents();
        setTitle("Tambah Data Kendaraan");
    }

    /** Constructor untuk mode EDIT data yang sudah ada. */
    public KendaraanTambahFrame(KendaraanTampilFrame parent, Kendaraan dataLama) {
        this.parent = parent;
        this.modeEdit = true;
        this.dataLama = dataLama;
        initComponents();
        setTitle("Edit Data Kendaraan");
        isiFormDenganDataLama();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);
        setContentPane(panel);

        int y = 25;
        JLabel lblNamaPemilik = new JLabel("Nama Pemilik:");
        lblNamaPemilik.setBounds(25, y, 120, 25);
        panel.add(lblNamaPemilik);
        txtNamaPemilik = new JTextField();
        txtNamaPemilik.setBounds(150, y, 220, 25);
        panel.add(txtNamaPemilik);

        y += 40;
        JLabel lblNoPolisi = new JLabel("Nomor Polisi:");
        lblNoPolisi.setBounds(25, y, 120, 25);
        panel.add(lblNoPolisi);
        txtNoPolisi = new JTextField();
        txtNoPolisi.setBounds(150, y, 220, 25);
        panel.add(txtNoPolisi);

        y += 40;
        JLabel lblMerk = new JLabel("Merk:");
        lblMerk.setBounds(25, y, 120, 25);
        panel.add(lblMerk);
        txtMerk = new JTextField();
        txtMerk.setBounds(150, y, 220, 25);
        panel.add(txtMerk);

        y += 40;
        JLabel lblTipe = new JLabel("Tipe:");
        lblTipe.setBounds(25, y, 120, 25);
        panel.add(lblTipe);
        txtTipe = new JTextField();
        txtTipe.setBounds(150, y, 220, 25);
        panel.add(txtTipe);

        y += 40;
        JLabel lblTahun = new JLabel("Tahun:");
        lblTahun.setBounds(25, y, 120, 25);
        panel.add(lblTahun);
        txtTahun = new JTextField();
        txtTahun.setBounds(150, y, 220, 25);
        panel.add(txtTahun);

        y += 60;
        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(25, y, 100, 35);
        btnSimpan.addActionListener(e -> simpanData());
        panel.add(btnSimpan);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(150, y, 100, 35);
        btnReset.addActionListener(e -> resetForm());
        panel.add(btnReset);

        JButton btnKembali = new JButton("Kembali");
        btnKembali.setBounds(270, y, 100, 35);
        btnKembali.addActionListener(e -> dispose());
        panel.add(btnKembali);
    }

    private void isiFormDenganDataLama() {
        txtNamaPemilik.setText(dataLama.getNamaPemilik());
        txtNoPolisi.setText(dataLama.getNoPolisi());
        txtMerk.setText(dataLama.getMerk());
        txtTipe.setText(dataLama.getTipe());
        txtTahun.setText(String.valueOf(dataLama.getTahun()));
    }

    private void resetForm() {
        txtNamaPemilik.setText("");
        txtNoPolisi.setText("");
        txtMerk.setText("");
        txtTipe.setText("");
        txtTahun.setText("");
    }

    /**
     * Validasi seluruh input form sesuai ketentuan:
     * - Semua field wajib diisi
     * - Nomor polisi tidak boleh kosong
     * - Tahun kendaraan hanya boleh angka
     * Mengembalikan pesan error, atau null jika semua valid.
     */
    private String validasi() {
        String namaPemilik = txtNamaPemilik.getText().trim();
        String noPolisi = txtNoPolisi.getText().trim();
        String merk = txtMerk.getText().trim();
        String tipe = txtTipe.getText().trim();
        String tahun = txtTahun.getText().trim();

        if (namaPemilik.isEmpty() || noPolisi.isEmpty() || merk.isEmpty()
                || tipe.isEmpty() || tahun.isEmpty()) {
            return "Semua field wajib diisi!";
        }
        if (!tahun.matches("\\d+")) {
            return "Tahun kendaraan hanya boleh berupa angka!";
        }
        return null;
    }

    private void simpanData() {
        String pesanError = validasi();
        if (pesanError != null) {
            JOptionPane.showMessageDialog(this, pesanError, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaPemilik = txtNamaPemilik.getText().trim();
        String noPolisi = txtNoPolisi.getText().trim();
        String merk = txtMerk.getText().trim();
        String tipe = txtTipe.getText().trim();
        int tahun = Integer.parseInt(txtTahun.getText().trim());

        try {
            if (modeEdit) {
                updateData(namaPemilik, noPolisi, merk, tipe, tahun);
            } else {
                insertData(namaPemilik, noPolisi, merk, tipe, tahun);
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

    private void insertData(String namaPemilik, String noPolisi, String merk,
                             String tipe, int tahun) throws SQLException {
        String sql = "INSERT INTO kendaraan (nama_pemilik, no_polisi, merk, tipe, tahun) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaPemilik);
            ps.setString(2, noPolisi);
            ps.setString(3, merk);
            ps.setString(4, tipe);
            ps.setInt(5, tahun);
            ps.executeUpdate();
        }
    }

    private void updateData(String namaPemilik, String noPolisi, String merk,
                             String tipe, int tahun) throws SQLException {
        String sql = "UPDATE kendaraan SET nama_pemilik = ?, no_polisi = ?, merk = ?, "
                + "tipe = ?, tahun = ? WHERE id_kendaraan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaPemilik);
            ps.setString(2, noPolisi);
            ps.setString(3, merk);
            ps.setString(4, tipe);
            ps.setInt(5, tahun);
            ps.setInt(6, dataLama.getIdKendaraan());
            ps.executeUpdate();
        }
    }
}
