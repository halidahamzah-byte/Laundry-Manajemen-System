package laundry.service;

import laundry.model.Pelanggan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganService {

    // 1. Menambahkan pelanggan
    public boolean tambahPelanggan(Pelanggan pelanggan) {

        String sql = "INSERT INTO pelanggan "
                + "(nama, no_telepon, alamat) "
                + "VALUES (?, ?, ?)";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getNoTelepon());
            ps.setString(3, pelanggan.getAlamat());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Menampilkan seluruh pelanggan
    public List<Pelanggan> tampilPelanggan() {

        List<Pelanggan> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pelanggan";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pelanggan pelanggan = new Pelanggan(
                        rs.getInt("id_pelanggan"),
                        rs.getString("nama"),
                        rs.getString("no_telepon"),
                        rs.getString("alamat")
                );

                daftar.add(pelanggan);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    // 3. Mengubah data pelanggan
    public boolean ubahPelanggan(Pelanggan pelanggan) {

        String sql = "UPDATE pelanggan SET nama = ?, "
                + "no_telepon = ?, alamat = ? "
                + "WHERE id_pelanggan = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getNoTelepon());
            ps.setString(3, pelanggan.getAlamat());
            ps.setInt(4, pelanggan.getIdPelanggan());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Menghapus pelanggan
    public boolean hapusPelanggan(int idPelanggan) {

        String sql = "DELETE FROM pelanggan "
                + "WHERE id_pelanggan = ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, idPelanggan);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}