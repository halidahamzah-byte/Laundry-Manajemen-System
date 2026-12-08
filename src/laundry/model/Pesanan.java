package laundry.model;

public class Pesanan {

    private int idPesanan;
    private int idPelanggan;
    private int idUser;
    private int idLayanan;
    private double berat;
    private double totalHarga;
    private String status;
    private String tanggalPesanan;
    private String estimasiSelesai;

    public Pesanan(int idPesanan, int idPelanggan, int idUser,
                   int idLayanan, double berat, double totalHarga,
                   String status, String tanggalPesanan,
                   String estimasiSelesai) {

        this.idPesanan = idPesanan;
        this.idPelanggan = idPelanggan;
        this.idUser = idUser;
        this.idLayanan = idLayanan;
        this.berat = berat;
        this.totalHarga = totalHarga;
        this.status = status;
        this.tanggalPesanan = tanggalPesanan;
        this.estimasiSelesai = estimasiSelesai;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public int getIdUser() {
        return idUser;
    }

    public int getIdLayanan() {
        return idLayanan;
    }

    public double getBerat() {
        return berat;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public String getStatus() {
        return status;
    }

    public String getTanggalPesanan() {
        return tanggalPesanan;
    }

    public String getEstimasiSelesai() {
        return estimasiSelesai;
    }

    public void setBerat(double berat) {
        this.berat = berat;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setEstimasiSelesai(String estimasiSelesai) {
        this.estimasiSelesai = estimasiSelesai;
    }
}