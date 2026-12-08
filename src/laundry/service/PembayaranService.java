package laundry.service;

import laundry.model.Pembayaran;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PembayaranService {

    // Menampilkan semua pembayaran
    public List<Pembayaran> tampilPembayaran() {

        List<Pembayaran> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pembayaran ORDER BY id_pembayaran DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pembayaran pembayaran = new Pembayaran(
                        rs.getInt("id_pembayaran"),
                        rs.getInt("id_pesanan"),
                        rs.getDouble("jumlah_bayar"),
                        rs.getString("metode_pembayaran"),
                        rs.getString("tanggal_bayar")
                );

                daftar.add(pembayaran);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // Menambahkan pembayaran
    public boolean tambahPembayaran(Pembayaran pembayaran) {

        String sql = "INSERT INTO pembayaran "
                + "(id_pesanan, jumlah_bayar, metode_pembayaran, tanggal_bayar) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pembayaran.getIdPesanan());
            ps.setDouble(2, pembayaran.getJumlahBayar());
            ps.setString(3, pembayaran.getMetodePembayaran());
            ps.setDate(4, Date.valueOf(pembayaran.getTanggalBayar()));

            return ps.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Menghapus pembayaran
    public boolean hapusPembayaran(int idPembayaran) {

        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPembayaran);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mengecek apakah pesanan sudah dibayar
    public boolean pesananSudahDibayar(int idPesanan) {

        String sql = "SELECT COUNT(*) FROM pembayaran WHERE id_pesanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPesanan);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}