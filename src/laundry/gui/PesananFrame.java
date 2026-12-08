package laundry.gui;

import laundry.model.Pelanggan;
import laundry.model.Layanan;
import laundry.model.Pesanan;
import laundry.service.PelangganService;
import laundry.service.LayananService;
import laundry.service.PesananService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class PesananFrame extends JFrame {

    private JComboBox<String> cbPelanggan;
    private JComboBox<String> cbLayanan;
    private JComboBox<String> cbStatus;

    private JTextField txtBerat;
    private JTextField txtTotal;
    private JTextField txtTanggal;
    private JTextField txtEstimasi;

    private JTable tabelPesanan;
    private DefaultTableModel modelTabel;

    private final PelangganService pelangganService =
            new PelangganService();

    private final LayananService layananService =
            new LayananService();

    private final PesananService pesananService =
            new PesananService();

    private int idTerpilih = -1;
    private final int idUser;

    public PesananFrame(int idUser) {

        this.idUser = idUser;

        setTitle("Laundry Management System - Data Pesanan");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        buatTampilan();
        muatPilihan();
        tampilkanData();
        updateEstimasi();
    }

    private void buatTampilan() {

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel judul = new JLabel("MANAJEMEN PESANAN LAUNDRY");
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setHorizontalAlignment(SwingConstants.CENTER);

        panelUtama.add(judul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(7, 2, 10, 10));
        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Pesanan")
        );

        cbPelanggan = new JComboBox<>();
        cbLayanan = new JComboBox<>();

        txtBerat = new JTextField();
        txtTotal = new JTextField();
        txtTotal.setEditable(false);

        txtTanggal = new JTextField(LocalDate.now().toString());

        txtEstimasi = new JTextField();
        txtEstimasi.setEditable(false);

        cbStatus = new JComboBox<>(new String[]{
                "DITERIMA",
                "DICUCI",
                "DISETRIKA",
                "SIAP_DIAMBIL",
                "SELESAI"
        });

        panelForm.add(new JLabel("Pelanggan"));
        panelForm.add(cbPelanggan);

        panelForm.add(new JLabel("Layanan"));
        panelForm.add(cbLayanan);

        panelForm.add(new JLabel("Berat Cucian (Kg)"));
        panelForm.add(txtBerat);

        panelForm.add(new JLabel("Total Harga (Rp)"));
        panelForm.add(txtTotal);

        panelForm.add(new JLabel("Tanggal Pesanan (YYYY-MM-DD)"));
        panelForm.add(txtTanggal);

        panelForm.add(new JLabel("Estimasi Selesai (Otomatis)"));
        panelForm.add(txtEstimasi);

        panelForm.add(new JLabel("Status Pesanan"));
        panelForm.add(cbStatus);

        JButton btnHitung = new JButton("Hitung Total");
        JButton btnTambah = new JButton("Tambah Pesanan");
        JButton btnEditStatus = new JButton("Ubah Status");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel panelTombol = new JPanel(new FlowLayout());

        panelTombol.add(btnHitung);
        panelTombol.add(btnTambah);
        panelTombol.add(btnEditStatus);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        modelTabel = new DefaultTableModel(
                new String[]{
                        "ID", "ID Pelanggan", "ID Layanan",
                        "Nama Layanan", "Berat (Kg)",
                        "Total Harga", "Status",
                        "Tanggal Pesanan", "Estimasi Selesai"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPesanan = new JTable(modelTabel);
        tabelPesanan.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabelPesanan);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Daftar Pesanan")
        );

        JPanel panelIsi = new JPanel(new BorderLayout(10, 10));
        panelIsi.add(panelAtas, BorderLayout.NORTH);
        panelIsi.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelIsi, BorderLayout.CENTER);

        add(panelUtama);

        btnHitung.addActionListener(e -> hitungTotal());
        btnTambah.addActionListener(e -> tambahPesanan());
        btnEditStatus.addActionListener(e -> ubahStatus());
        btnHapus.addActionListener(e -> hapusPesanan());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        txtBerat.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                hitungTotalOtomatis();
            }
        });

        cbLayanan.addActionListener(e -> {
            hitungTotalOtomatis();
            updateEstimasi();
        });

        txtTanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateEstimasi();
            }
        });

        tabelPesanan.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        pilihData();
                    }
                });
    }

    private void muatPilihan() {

        cbPelanggan.removeAllItems();
        cbLayanan.removeAllItems();

        List<Pelanggan> pelanggan =
                pelangganService.tampilPelanggan();

        for (Pelanggan p : pelanggan) {
            cbPelanggan.addItem(
                    p.getIdPelanggan() + " - " + p.getNama()
            );
        }

        List<Layanan> layanan =
                layananService.tampilLayanan();

        for (Layanan l : layanan) {
            cbLayanan.addItem(
                    l.getIdLayanan() + " - " +
                            l.getNamaLayanan() + " (Rp " +
                            String.format("%.0f", l.getHargaPerKg())
                            + "/kg)"
            );
        }
    }

    private int ambilId(JComboBox<String> combo) {

        String pilihan = (String) combo.getSelectedItem();

        if (pilihan == null) {
            return -1;
        }

        return Integer.parseInt(pilihan.split(" - ")[0]);
    }

    // Memeriksa apakah layanan yang dipilih adalah Express
    private boolean isExpress() {

        String pilihan = (String) cbLayanan.getSelectedItem();

        return pilihan != null &&
                pilihan.toLowerCase().contains("express");
    }

    // Menghitung estimasi selesai secara otomatis
    private void updateEstimasi() {

        try {

            LocalDate tanggal = LocalDate.parse(
                    txtTanggal.getText().trim()
            );

            int lamaHari = isExpress() ? 1 : 2;

            LocalDate estimasi = tanggal.plusDays(lamaHari);

            txtEstimasi.setText(estimasi.toString());

        } catch (DateTimeParseException e) {
            txtEstimasi.setText("");
        }
    }

    private void hitungTotal() {

        try {

            int idLayanan = ambilId(cbLayanan);

            if (idLayanan == -1) {
                JOptionPane.showMessageDialog(
                        this, "Pilih layanan terlebih dahulu!"
                );
                return;
            }

            double berat = Double.parseDouble(
                    txtBerat.getText().trim()
            );

            if (berat <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Berat harus lebih dari 0!"
                );
                return;
            }

            for (Layanan l : layananService.tampilLayanan()) {

                if (l.getIdLayanan() == idLayanan) {

                    double total = berat * l.getHargaPerKg();

                    NumberFormat format = NumberFormat
                            .getIntegerInstance(
                                    Locale.forLanguageTag("id-ID")
                            );

                    txtTotal.setText(format.format(total));
                    return;
                }
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Berat harus berupa angka!"
            );
        }
    }

    private void hitungTotalOtomatis() {

        try {

            if (txtBerat.getText().trim().isEmpty()
                    || cbLayanan.getSelectedItem() == null) {
                txtTotal.setText("");
                return;
            }

            double berat = Double.parseDouble(
                    txtBerat.getText().trim()
            );

            if (berat <= 0) {
                txtTotal.setText("");
                return;
            }

            int idLayanan = ambilId(cbLayanan);

            for (Layanan l : layananService.tampilLayanan()) {

                if (l.getIdLayanan() == idLayanan) {

                    double total = berat * l.getHargaPerKg();

                    txtTotal.setText(String.format("%.0f", total));
                    return;
                }
            }

        } catch (NumberFormatException e) {
            txtTotal.setText("");
        }
    }

    private void tambahPesanan() {

        try {

            int idPelanggan = ambilId(cbPelanggan);
            int idLayanan = ambilId(cbLayanan);

            if (idPelanggan == -1 || idLayanan == -1) {
                JOptionPane.showMessageDialog(
                        this, "Pilih pelanggan dan layanan!"
                );
                return;
            }

            double berat = Double.parseDouble(
                    txtBerat.getText().trim()
            );

            if (berat <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Berat harus lebih dari 0!"
                );
                return;
            }

            if (txtTotal.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "Hitung total harga terlebih dahulu!"
                );
                return;
            }

            LocalDate tanggal = LocalDate.parse(
                    txtTanggal.getText().trim()
            );

            // Estimasi dihitung ulang berdasarkan layanan
            int lamaHari = isExpress() ? 1 : 2;
            LocalDate estimasi = tanggal.plusDays(lamaHari);

            txtEstimasi.setText(estimasi.toString());

            double total = Double.parseDouble(
                    txtTotal.getText().trim().replace(".", "")
            );

            Pesanan pesanan = new Pesanan(
                    0,
                    idPelanggan,
                    idUser,
                    idLayanan,
                    berat,
                    total,
                    cbStatus.getSelectedItem().toString(),
                    tanggal.toString(),
                    estimasi.toString()
            );

            if (pesananService.tambahPesanan(pesanan)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pesanan berhasil ditambahkan!\n" +
                                "Jenis: " +
                                (isExpress() ? "EXPRESS" : "REGULER") +
                                "\nEstimasi selesai: " + estimasi
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this, "Gagal menambahkan pesanan!"
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Periksa kembali berat dan harga!"
            );

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal salah. Gunakan YYYY-MM-DD!"
            );
        }
    }

    private String cariNamaLayanan(int idLayanan) {

        for (Layanan l : layananService.tampilLayanan()) {

            if (l.getIdLayanan() == idLayanan) {
                return l.getNamaLayanan();
            }
        }

        return "-";
    }

    private void tampilkanData() {

        modelTabel.setRowCount(0);

        List<Pesanan> daftar = pesananService.tampilPesanan();

        for (Pesanan p : daftar) {

            modelTabel.addRow(new Object[]{
                    p.getIdPesanan(),
                    p.getIdPelanggan(),
                    p.getIdLayanan(),
                    cariNamaLayanan(p.getIdLayanan()),
                    p.getBerat(),
                    String.format("%.0f", p.getTotalHarga()),
                    p.getStatus(),
                    p.getTanggalPesanan(),
                    p.getEstimasiSelesai()
            });
        }
    }

    private void pilihData() {

        int baris = tabelPesanan.getSelectedRow();

        if (baris != -1) {

            idTerpilih = Integer.parseInt(
                    modelTabel.getValueAt(baris, 0).toString()
            );

            int idLayanan = Integer.parseInt(
                    modelTabel.getValueAt(baris, 2).toString()
            );

            for (int i = 0; i < cbLayanan.getItemCount(); i++) {

                String pilihan = cbLayanan.getItemAt(i);

                if (Integer.parseInt(pilihan.split(" - ")[0])
                        == idLayanan) {
                    cbLayanan.setSelectedIndex(i);
                    break;
                }
            }

            txtBerat.setText(
                    modelTabel.getValueAt(baris, 4).toString()
            );

            txtTotal.setText(
                    modelTabel.getValueAt(baris, 5).toString()
            );

            cbStatus.setSelectedItem(
                    modelTabel.getValueAt(baris, 6).toString()
            );

            txtTanggal.setText(
                    modelTabel.getValueAt(baris, 7).toString()
            );

            txtEstimasi.setText(
                    modelTabel.getValueAt(baris, 8).toString()
            );
        }
    }

    private void ubahStatus() {

        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih pesanan terlebih dahulu!"
            );
            return;
        }

        String status = cbStatus.getSelectedItem().toString();

        if (pesananService.ubahStatus(idTerpilih, status)) {

            JOptionPane.showMessageDialog(
                    this, "Status pesanan berhasil diubah!"
            );

            tampilkanData();
            bersihkanForm();

        } else {

            JOptionPane.showMessageDialog(
                    this, "Gagal mengubah status pesanan!"
            );
        }
    }

    private void hapusPesanan() {

        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih pesanan yang ingin dihapus!"
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus pesanan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            if (pesananService.hapusPesanan(idTerpilih)) {

                JOptionPane.showMessageDialog(
                        this, "Pesanan berhasil dihapus!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menghapus. Pesanan mungkin sudah memiliki pembayaran."
                );
            }
        }
    }

    private void bersihkanForm() {

        txtBerat.setText("");
        txtTotal.setText("");

        txtTanggal.setText(LocalDate.now().toString());

        cbStatus.setSelectedIndex(0);

        idTerpilih = -1;

        tabelPesanan.clearSelection();

        updateEstimasi();
    }
}