package view;

import config.Koneksi;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Kendaraan;
import model.Servis;

/**
 * ServisTambahFrame
 * ----------------------------------------------------
 * Form untuk menambah data servis baru maupun mengedit data
 * servis yang sudah ada. Daftar kendaraan pada JComboBox
 * diambil langsung dari tabel kendaraan melalui JDBC.
 */
public class ServisTambahFrame extends JFrame {

    private JComboBox<Kendaraan> cmbKendaraan;
    private JTextField txtTanggal; // format: yyyy-MM-dd
    private JTextField txtJenisServis;
    private JTextField txtBiaya;
    private JComboBox<String> cmbStatus;

    private final ServisTampilFrame parent;
    private final boolean modeEdit;
    private final Servis dataLama;

    /** Constructor untuk mode TAMBAH data baru. */
    public ServisTambahFrame(ServisTampilFrame parent) {
        this.parent = parent;
        this.modeEdit = false;
        this.dataLama = null;
        initComponents();
        setTitle("Tambah Data Servis");
        muatDaftarKendaraan();
    }

    /** Constructor untuk mode EDIT data yang sudah ada. */
    public ServisTambahFrame(ServisTampilFrame parent, Servis dataLama) {
        this.parent = parent;
        this.modeEdit = true;
        this.dataLama = dataLama;
        initComponents();
        setTitle("Edit Data Servis");
        muatDaftarKendaraan();
        isiFormDenganDataLama();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);
        setContentPane(panel);

        int y = 25;
        JLabel lblKendaraan = new JLabel("Pilih Kendaraan:");
        lblKendaraan.setBounds(25, y, 140, 25);
        panel.add(lblKendaraan);
        cmbKendaraan = new JComboBox<>();
        cmbKendaraan.setBounds(170, y, 230, 25);
        panel.add(cmbKendaraan);

        y += 40;
        JLabel lblTanggal = new JLabel("Tanggal Servis:");
        lblTanggal.setBounds(25, y, 140, 25);
        panel.add(lblTanggal);
        txtTanggal = new JTextField();
        txtTanggal.setBounds(170, y, 230, 25);
        txtTanggal.setToolTipText("Format: yyyy-MM-dd, contoh: 2026-07-07");
        panel.add(txtTanggal);

        y += 40;
        JLabel lblJenis = new JLabel("Jenis Servis:");
        lblJenis.setBounds(25, y, 140, 25);
        panel.add(lblJenis);
        txtJenisServis = new JTextField();
        txtJenisServis.setBounds(170, y, 230, 25);
        panel.add(txtJenisServis);

        y += 40;
        JLabel lblBiaya = new JLabel("Biaya (Rp):");
        lblBiaya.setBounds(25, y, 140, 25);
        panel.add(lblBiaya);
        txtBiaya = new JTextField();
        txtBiaya.setBounds(170, y, 230, 25);
        panel.add(txtBiaya);

        y += 40;
        JLabel lblStatus = new JLabel("Status Servis:");
        lblStatus.setBounds(25, y, 140, 25);
        panel.add(lblStatus);
        cmbStatus = new JComboBox<>(new String[]{"Proses", "Selesai"});
        cmbStatus.setBounds(170, y, 230, 25);
        panel.add(cmbStatus);

        y += 60;
        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(25, y, 100, 35);
        btnSimpan.addActionListener(e -> simpanData());
        panel.add(btnSimpan);

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(160, y, 100, 35);
        btnReset.addActionListener(e -> resetForm());
        panel.add(btnReset);

        JButton btnKembali = new JButton("Kembali");
        btnKembali.setBounds(295, y, 100, 35);
        btnKembali.addActionListener(e -> dispose());
        panel.add(btnKembali);
    }

    /**
     * Mengambil seluruh data kendaraan dari database dan menampilkannya
     * sebagai pilihan pada JComboBox cmbKendaraan.
     */
    private void muatDaftarKendaraan() {
        Vector<Kendaraan> daftarKendaraan = new Vector<>();
        String sql = "SELECT id_kendaraan, nama_pemilik, no_polisi, merk, tipe, tahun "
                + "FROM kendaraan ORDER BY id_kendaraan";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarKendaraan.add(new Kendaraan(
                        rs.getInt("id_kendaraan"),
                        rs.getString("nama_pemilik"),
                        rs.getString("no_polisi"),
                        rs.getString("merk"),
                        rs.getString("tipe"),
                        rs.getInt("tahun")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengambil daftar kendaraan: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        cmbKendaraan.setModel(new DefaultComboBoxModel<>(daftarKendaraan));
    }

    private void isiFormDenganDataLama() {
        for (int i = 0; i < cmbKendaraan.getItemCount(); i++) {
            Kendaraan k = cmbKendaraan.getItemAt(i);
            if (k.getIdKendaraan() == dataLama.getIdKendaraan()) {
                cmbKendaraan.setSelectedIndex(i);
                break;
            }
        }
        txtTanggal.setText(dataLama.getTanggalServis());
        txtJenisServis.setText(dataLama.getJenisServis());
        txtBiaya.setText(String.valueOf(dataLama.getBiaya()));
        cmbStatus.setSelectedItem(dataLama.getStatusServis());
    }

    private void resetForm() {
        txtTanggal.setText("");
        txtJenisServis.setText("");
        txtBiaya.setText("");
        cmbStatus.setSelectedIndex(0);
    }

    /**
     * Validasi seluruh input form sesuai ketentuan:
     * - Semua field wajib diisi
     * - Biaya hanya boleh angka
     * - Format tanggal harus valid (yyyy-MM-dd)
     * Mengembalikan pesan error, atau null jika semua valid.
     */
    private String validasi() {
        if (cmbKendaraan.getSelectedItem() == null) {
            return "Data kendaraan tidak tersedia. Tambahkan data kendaraan terlebih dahulu!";
        }

        String tanggal = txtTanggal.getText().trim();
        String jenis = txtJenisServis.getText().trim();
        String biaya = txtBiaya.getText().trim();

        if (tanggal.isEmpty() || jenis.isEmpty() || biaya.isEmpty()) {
            return "Semua field wajib diisi!";
        }
        if (!tanggal.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return "Format tanggal harus yyyy-MM-dd, contoh: 2026-07-07";
        }
        if (!biaya.matches("\\d+(\\.\\d+)?")) {
            return "Biaya hanya boleh berupa angka!";
        }
        return null;
    }

    private void simpanData() {
        String pesanError = validasi();
        if (pesanError != null) {
            JOptionPane.showMessageDialog(this, pesanError, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kendaraan kendaraanTerpilih = (Kendaraan) cmbKendaraan.getSelectedItem();
        String tanggal = txtTanggal.getText().trim();
        String jenis = txtJenisServis.getText().trim();
        double biaya = Double.parseDouble(txtBiaya.getText().trim());
        String status = cmbStatus.getSelectedItem().toString();

        try {
            if (modeEdit) {
                updateData(kendaraanTerpilih.getIdKendaraan(), tanggal, jenis, biaya, status);
            } else {
                insertData(kendaraanTerpilih.getIdKendaraan(), tanggal, jenis, biaya, status);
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

    private void insertData(int idKendaraan, String tanggal, String jenis,
                             double biaya, String status) throws SQLException {
        String sql = "INSERT INTO servis (id_kendaraan, tanggal_servis, jenis_servis, biaya, status_servis) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKendaraan);
            ps.setString(2, tanggal);
            ps.setString(3, jenis);
            ps.setDouble(4, biaya);
            ps.setString(5, status);
            ps.executeUpdate();
        }
    }

    private void updateData(int idKendaraan, String tanggal, String jenis,
                             double biaya, String status) throws SQLException {
        String sql = "UPDATE servis SET id_kendaraan = ?, tanggal_servis = ?, jenis_servis = ?, "
                + "biaya = ?, status_servis = ? WHERE id_servis = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKendaraan);
            ps.setString(2, tanggal);
            ps.setString(3, jenis);
            ps.setDouble(4, biaya);
            ps.setString(5, status);
            ps.setInt(6, dataLama.getIdServis());
            ps.executeUpdate();
        }
    }
}
