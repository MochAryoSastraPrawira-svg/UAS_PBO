package model;

/**
 * Model class untuk tabel `servis`.
 * Merepresentasikan satu baris data servis kendaraan.
 * `namaTampil` bersifat opsional, dipakai untuk menampilkan
 * info kendaraan (hasil JOIN) pada JTable.
 */
public class Servis {

    private int idServis;
    private int idKendaraan;
    private String tanggalServis; // format: yyyy-MM-dd
    private String jenisServis;
    private double biaya;
    private String statusServis;
    private String infoKendaraan; // hasil join, hanya untuk ditampilkan di tabel

    public Servis() {
    }

    public Servis(int idServis, int idKendaraan, String tanggalServis,
                  String jenisServis, double biaya, String statusServis) {
        this.idServis = idServis;
        this.idKendaraan = idKendaraan;
        this.tanggalServis = tanggalServis;
        this.jenisServis = jenisServis;
        this.biaya = biaya;
        this.statusServis = statusServis;
    }

    public Servis(int idKendaraan, String tanggalServis, String jenisServis,
                  double biaya, String statusServis) {
        this.idKendaraan = idKendaraan;
        this.tanggalServis = tanggalServis;
        this.jenisServis = jenisServis;
        this.biaya = biaya;
        this.statusServis = statusServis;
    }

    public int getIdServis() {
        return idServis;
    }

    public void setIdServis(int idServis) {
        this.idServis = idServis;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public String getTanggalServis() {
        return tanggalServis;
    }

    public void setTanggalServis(String tanggalServis) {
        this.tanggalServis = tanggalServis;
    }

    public String getJenisServis() {
        return jenisServis;
    }

    public void setJenisServis(String jenisServis) {
        this.jenisServis = jenisServis;
    }

    public double getBiaya() {
        return biaya;
    }

    public void setBiaya(double biaya) {
        this.biaya = biaya;
    }

    public String getStatusServis() {
        return statusServis;
    }

    public void setStatusServis(String statusServis) {
        this.statusServis = statusServis;
    }

    public String getInfoKendaraan() {
        return infoKendaraan;
    }

    public void setInfoKendaraan(String infoKendaraan) {
        this.infoKendaraan = infoKendaraan;
    }
}
