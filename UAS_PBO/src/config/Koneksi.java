package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Class Koneksi
 * ----------------------------------------------------
 * Menangani semua koneksi ke database MySQL (db_bengkel)
 * menggunakan JDBC. Class ini dipakai oleh seluruh
 * frame/form yang membutuhkan akses database.
 *
 * Catatan: Sebelum menjalankan project, pastikan driver
 * JDBC MySQL (mysql-connector-j-x.x.x.jar) sudah
 * ditambahkan ke Library project di NetBeans.
 */
public class Koneksi {

    // ==== KONFIGURASI DATABASE (ubah sesuai environment Anda) ====
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "db_bengkel";
    private static final String USER     = "root";
    private static final String PASSWORD = ""; // sesuaikan dengan password MySQL Anda

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    /**
     * Membuka dan mengembalikan Connection baru ke database.
     * Jika gagal, akan menampilkan JOptionPane error dan
     * mengembalikan null.
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Driver JDBC MySQL tidak ditemukan!\n"
                    + "Pastikan mysql-connector-j sudah ditambahkan ke Library project.\n"
                    + e.getMessage(),
                    "Error Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal terhubung ke database db_bengkel!\n"
                    + "Periksa apakah MySQL sudah running dan konfigurasi sudah benar.\n"
                    + e.getMessage(),
                    "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
        return conn;
    }

    /**
     * Menutup Connection dengan aman (tidak melempar exception
     * jika koneksi sudah null / tertutup).
     */
    public static void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
