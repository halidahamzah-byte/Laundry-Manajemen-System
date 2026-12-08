package laundry.service;

import laundry.model.Pesanan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PesananService {

    // Menampilkan semua pesanan
    public List<Pesanan> tampilPesanan() {

        List<Pesanan> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pesanan ORDER BY id_pesanan DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pesanan pesanan = new Pesanan(
                        rs.getInt("id_pesanan"),
                        rs.getInt("id_pelanggan"),
                        rs.getInt("id_user"),
                        rs.getInt("id_layanan"),
                        rs.getDouble("berat"),
                        rs.getDouble("total_harga"),
                        rs.getString("status"),
                        rs.getString("tanggal_pesanan"),
                        rs.getString("estimasi_selesai")
                );

                daftar.add(pesanan);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // Menambahkan pesanan
    public boolean tambahPesanan(Pesanan pesanan) {

        String sql = "INSERT INTO pesanan "
                + "(id_pelanggan, id_user, id_layanan, berat, "
                + "total_harga, status, tanggal_pesanan, estimasi_selesai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pesanan.getIdPelanggan());
            ps.setInt(2, pesanan.getIdUser());
            ps.setInt(3, pesanan.getIdLayanan());
            ps.setDouble(4, pesanan.getBerat());
            ps.setDouble(5, pesanan.getTotalHarga());
            ps.setString(6, pesanan.getStatus());
            ps.setDate(7, Date.valueOf(pesanan.getTanggalPesanan()));
            ps.setDate(8, Date.valueOf(pesanan.getEstimasiSelesai()));

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mengubah status pesanan
    public boolean ubahStatus(int idPesanan, String status) {

        String sql = "UPDATE pesanan SET status = ? WHERE id_pesanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idPesanan);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Menghapus pesanan
    public boolean hapusPesanan(int idPesanan) {

        String sql = "DELETE FROM pesanan WHERE id_pesanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPesanan);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}