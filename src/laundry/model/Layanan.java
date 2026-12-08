package laundry.model;

public class Layanan {

    private int idLayanan;
    private String namaLayanan;
    private double hargaPerKg;

    public Layanan(int idLayanan, String namaLayanan, double hargaPerKg) {
        this.idLayanan = idLayanan;
        this.namaLayanan = namaLayanan;
        this.hargaPerKg = hargaPerKg;
    }

    public int getIdLayanan() {
        return idLayanan;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public double getHargaPerKg() {
        return hargaPerKg;
    }

    public void setNamaLayanan(String namaLayanan) {
        this.namaLayanan = namaLayanan;
    }

    public void setHargaPerKg(double hargaPerKg) {
        this.hargaPerKg = hargaPerKg;
    }
}