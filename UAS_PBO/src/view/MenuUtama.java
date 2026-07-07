package view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * MenuUtama
 * ----------------------------------------------------
 * Frame menu utama aplikasi. Menampilkan tombol navigasi
 * menuju masing-masing modul (Users, Kendaraan, Servis).
 */
public class MenuUtama extends JFrame {

    public MenuUtama() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistem Manajemen Bengkel Kendaraan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(245, 247, 250));
        setContentPane(panel);

        JLabel lblJudul = new JLabel("SISTEM MANAJEMEN BENGKEL", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setBounds(25, 30, 400, 30);
        panel.add(lblJudul);

        JLabel lblSub = new JLabel("Kelola data pengguna, kendaraan, dan servis", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(25, 60, 400, 20);
        panel.add(lblSub);

        JButton btnUsers = buatTombol("Data Users", 110);
        btnUsers.addActionListener(e -> {
            new UserTampilFrame().setVisible(true);
            this.setVisible(false);
        });
        panel.add(btnUsers);

        JButton btnKendaraan = buatTombol("Data Kendaraan", 170);
        btnKendaraan.addActionListener(e -> {
            new KendaraanTampilFrame().setVisible(true);
            this.setVisible(false);
        });
        panel.add(btnKendaraan);

        JButton btnServis = buatTombol("Data Servis", 230);
        btnServis.addActionListener(e -> {
            new ServisTampilFrame().setVisible(true);
            this.setVisible(false);
        });
        panel.add(btnServis);

        JButton btnKeluar = buatTombol("Keluar", 300);
        btnKeluar.setBackground(new Color(220, 53, 69));
        btnKeluar.setForeground(Color.black);
        btnKeluar.addActionListener(e -> {
            int pilih = JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin keluar dari aplikasi?",
                    "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
            if (pilih == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        panel.add(btnKeluar);
    }

    /**
     * Helper untuk membuat tombol menu dengan ukuran dan posisi konsisten.
     */
    private JButton buatTombol(String teks, int posisiY) {
        JButton btn = new JButton(teks);
        btn.setBounds(75, posisiY, 300, 45);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(255, 255, 255));
        return btn;
    }

    /**
     * Dipanggil oleh frame Tampil ketika tombol "Kembali ke Menu" ditekan,
     * agar MenuUtama tampil kembali.
     */
    public void tampilkanKembali() {
        this.setVisible(true);
    }
}
