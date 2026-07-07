package model;

/**
 * Model class untuk tabel `kendaraan`.
 * Merepresentasikan satu baris data kendaraan pelanggan.
 */
public class Kendaraan {

    private int idKendaraan;
    private String namaPemilik;
    private String noPolisi;
    private String merk;
    private String tipe;
    private int tahun;

    public Kendaraan() {
    }

    public Kendaraan(int idKendaraan, String namaPemilik, String noPolisi,
                      String merk, String tipe, int tahun) {
        this.idKendaraan = idKendaraan;
        this.namaPemilik = namaPemilik;
        this.noPolisi = noPolisi;
        this.merk = merk;
        this.tipe = tipe;
        this.tahun = tahun;
    }

    public Kendaraan(String namaPemilik, String noPolisi, String merk, String tipe, int tahun) {
        this.namaPemilik = namaPemilik;
        this.noPolisi = noPolisi;
        this.merk = merk;
        this.tipe = tipe;
        this.tahun = tahun;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public String getNamaPemilik() {
        return namaPemilik;
    }

    public void setNamaPemilik(String namaPemilik) {
        this.namaPemilik = namaPemilik;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        this.noPolisi = noPolisi;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    /**
     * Digunakan untuk menampilkan pilihan kendaraan pada JComboBox
     * di ServisTambahFrame, misal: "1 - DA 1234 AB (Honda Beat)"
     */
    @Override
    public String toString() {
        return idKendaraan + " - " + noPolisi + " (" + merk + " " + tipe + ")";
    }
}
