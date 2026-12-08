package laundry.gui;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private String nama;
    private String role;
    private int idUser;

    public DashboardFrame(String nama, String role, int idUser) {

        this.nama = nama;
        this.role = role;
        this.idUser = idUser;

        setTitle("Laundry Management System - Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buatTampilan();
    }

    private void buatTampilan() {

        JPanel panelUtama = new JPanel(new BorderLayout(15, 15));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel judul = new JLabel(
                "LAUNDRY MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel sambutan = new JLabel(
                "Selamat datang, " + nama + " (" + role + ")",
                SwingConstants.CENTER
        );

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 5, 5));
        panelJudul.add(judul);
        panelJudul.add(sambutan);

        panelUtama.add(panelJudul, BorderLayout.NORTH);

        JPanel panelMenu = new JPanel(new GridLayout(2, 2, 15, 15));

        JButton btnPelanggan = new JButton("Data Pelanggan");
        JButton btnLayanan = new JButton("Data Layanan");
        JButton btnPesanan = new JButton("Data Pesanan");
        JButton btnPembayaran = new JButton("Data Pembayaran");

        Font font = new Font("Arial", Font.BOLD, 16);

        btnPelanggan.setFont(font);
        btnLayanan.setFont(font);
        btnPesanan.setFont(font);
        btnPembayaran.setFont(font);

        panelMenu.add(btnPelanggan);

        // Menu layanan hanya ditampilkan untuk Admin
        if (role != null && role.equalsIgnoreCase("ADMIN")) {
            panelMenu.add(btnLayanan);
        }

        panelMenu.add(btnPesanan);
        panelMenu.add(btnPembayaran);

        panelUtama.add(panelMenu, BorderLayout.CENTER);

        JButton btnKeluar = new JButton("Keluar");

        JPanel panelBawah = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        panelBawah.add(btnKeluar);
        panelUtama.add(panelBawah, BorderLayout.SOUTH);

        add(panelUtama);

        // Event tombol Data Pelanggan
        btnPelanggan.addActionListener(e ->
                new PelangganFrame().setVisible(true)
        );

        // Event tombol Data Layanan
        btnLayanan.addActionListener(e -> {

            if (role != null && role.equalsIgnoreCase("ADMIN")) {
                new LayananFrame(role).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Akses ditolak! Halaman ini khusus Admin.",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        // Event tombol Data Pesanan
        btnPesanan.addActionListener(e ->
                new PesananFrame(idUser).setVisible(true)
        );

        // Event tombol Data Pembayaran
        btnPembayaran.addActionListener(e ->
                new PembayaranFrame().setVisible(true)
        );

        // Event tombol Keluar / Logout
        btnKeluar.addActionListener(e -> {

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    "Yakin ingin keluar dari akun ini?",
                    "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (pilihan == JOptionPane.YES_OPTION) {

                LoginFrame login = new LoginFrame();
                login.setVisible(true);

                dispose();
            }
        });
    }
}