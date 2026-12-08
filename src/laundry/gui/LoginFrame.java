package laundry.gui;

import laundry.model.Admin;
import laundry.model.Kasir;
import laundry.model.Pengguna;
import laundry.interfaces.Login;
import laundry.service.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginFrame() {
        setTitle("Laundry Management System - Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buatTampilan();
    }

    private void buatTampilan() {

        JPanel panelUtama = new JPanel(new BorderLayout(15, 15));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel judul = new JLabel(
                "LAUNDRY MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );
        judul.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel subjudul = new JLabel(
                "Silakan Login untuk Melanjutkan",
                SwingConstants.CENTER
        );

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 5, 5));
        panelJudul.add(judul);
        panelJudul.add(subjudul);

        panelUtama.add(panelJudul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 15));

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        panelForm.add(new JLabel("Username"));
        panelForm.add(txtUsername);
        panelForm.add(new JLabel("Password"));
        panelForm.add(txtPassword);

        panelUtama.add(panelForm, BorderLayout.CENTER);

        JButton btnLogin = new JButton("LOGIN");
        JButton btnKeluar = new JButton("Keluar");

        JPanel panelTombol = new JPanel(new GridLayout(1, 2, 10, 10));
        panelTombol.add(btnLogin);
        panelTombol.add(btnKeluar);

        panelUtama.add(panelTombol, BorderLayout.SOUTH);

        add(panelUtama);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        btnKeluar.addActionListener(e -> System.exit(0));
    }

    private void prosesLogin() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username dan password wajib diisi!"
            );
            return;
        }

        String sql = "SELECT id_user, nama, username, password, role "
                + "FROM users WHERE username = ?";

        Connection conn = DatabaseConnection.getConnection();

        if (conn == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak dapat terhubung ke database!"
            );
            return;
        }

        try (conn;
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Username atau password salah!"
                    );
                    return;
                }

                int idUser = rs.getInt("id_user");
                String nama = rs.getString("nama");
                String usernameDB = rs.getString("username");
                String passwordDB = rs.getString("password");
                String role = rs.getString("role");

                Pengguna pengguna;

                if (role.equalsIgnoreCase("ADMIN")) {
                    pengguna = new Admin(
                            nama, usernameDB, passwordDB
                    );

                } else if (role.equalsIgnoreCase("KASIR")) {
                    pengguna = new Kasir(
                            nama, usernameDB, passwordDB
                    );

                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Role pengguna tidak dikenali!"
                    );
                    return;
                }

                Login login = (Login) pengguna;

                if (login.masuk(username, password)) {

                    String hakAkses = pengguna.getHakAkses();

                    JOptionPane.showMessageDialog(
                            this,
                            "Selamat datang, " + nama
                                    + " (" + hakAkses + ")!"
                    );

                    DashboardFrame dashboard =
                            new DashboardFrame(nama, role, idUser);

                    dashboard.setVisible(true);
                    dispose();

                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Username atau password salah!"
                    );
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan saat login: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}