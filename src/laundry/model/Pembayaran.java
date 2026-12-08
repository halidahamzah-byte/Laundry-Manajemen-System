package laundry.model;

public class Pembayaran {

    private int idPembayaran;
    private int idPesanan;
    private double jumlahBayar;
    private String metodePembayaran;
    private String tanggalBayar;

    public Pembayaran(int idPembayaran, int idPesanan,
                      double jumlahBayar, String metodePembayaran,
                      String tanggalBayar) {

        this.idPembayaran = idPembayaran;
        this.idPesanan = idPesanan;
        this.jumlahBayar = jumlahBayar;
        this.metodePembayaran = metodePembayaran;
        this.tanggalBayar = tanggalBayar;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public String getTanggalBayar() {
        return tanggalBayar;
    }

    public void setJumlahBayar(double jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }
}