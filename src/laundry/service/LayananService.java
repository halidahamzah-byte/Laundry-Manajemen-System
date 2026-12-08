package laundry.service;

import laundry.model.Layanan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LayananService {

    // Menampilkan semua layanan
    public List<Layanan> tampilLayanan() {

        List<Layanan> daftar = new ArrayList<>();

        String sql = "SELECT * FROM layanan";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Layanan layanan = new Layanan(
                        rs.getInt("id_layanan"),
                        rs.getString("nama_layanan"),
                        rs.getDouble("harga_per_kg")
                );

                daftar.add(layanan);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // Menambahkan layanan
    public boolean tambahLayanan(Layanan layanan) {

        String sql = "INSERT INTO layanan (nama_layanan, harga_per_kg) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, layanan.getNamaLayanan());
            ps.setDouble(2, layanan.getHargaPerKg());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mengubah layanan
    public boolean ubahLayanan(Layanan layanan) {

        String sql = "UPDATE layanan SET nama_layanan = ?, harga_per_kg = ? WHERE id_layanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, layanan.getNamaLayanan());
            ps.setDouble(2, layanan.getHargaPerKg());
            ps.setInt(3, layanan.getIdLayanan());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Menghapus layanan
    public boolean hapusLayanan(int idLayanan) {

        String sql = "DELETE FROM layanan WHERE id_layanan = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idLayanan);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}