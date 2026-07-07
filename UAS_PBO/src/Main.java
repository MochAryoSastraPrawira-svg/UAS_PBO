import view.MenuUtama;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point aplikasi Sistem Manajemen Bengkel Kendaraan.
 */
public class Main {

    public static void main(String[] args) {
        // Gunakan tampilan Look and Feel bawaan sistem agar lebih modern
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Gagal set Look and Feel: " + e.getMessage());
        }

        // Jalankan GUI pada Event Dispatch Thread (praktik terbaik Swing)
        SwingUtilities.invokeLater(() -> {
            MenuUtama menu = new MenuUtama();
            menu.setVisible(true);
        });
    }
}
