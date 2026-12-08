package laundry.gui;

import laundry.model.Pembayaran;
import laundry.model.Pesanan;
import laundry.service.PembayaranService;
import laundry.service.PesananService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PembayaranFrame extends JFrame {

    private JComboBox<String> cbPesanan;
    private JComboBox<String> cbMetode;

    private JTextField txtJumlahBayar;
    private JTextField txtTanggal;

    private JTable tabelPembayaran;
    private DefaultTableModel modelTabel;

    private final PembayaranService pembayaranService =
            new PembayaranService();

    private final PesananService pesananService =
            new PesananService();

    private int idTerpilih = -1;

    public PembayaranFrame() {

        setTitle("Laundry Management System - Pembayaran");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        buatTampilan();
        muatPesanan();
        tampilkanData();
    }

    private void buatTampilan() {

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel judul = new JLabel(
                "MANAJEMEN PEMBAYARAN LAUNDRY"
        );
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setHorizontalAlignment(SwingConstants.CENTER);

        panelUtama.add(judul, BorderLayout.NORTH);

        // Form pembayaran
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 10));
        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Pembayaran")
        );

        cbPesanan = new JComboBox<>();

        cbMetode = new JComboBox<>(new String[]{
                "TUNAI",
                "TRANSFER",
                "QRIS"
        });

        txtJumlahBayar = new JTextField();
        txtJumlahBayar.setEditable(false);

        txtTanggal = new JTextField(
                LocalDate.now().toString()
        );

        panelForm.add(new JLabel("Pesanan"));
        panelForm.add(cbPesanan);

        panelForm.add(new JLabel("Jumlah Bayar (Rp)"));
        panelForm.add(txtJumlahBayar);

        panelForm.add(new JLabel("Metode Pembayaran"));
        panelForm.add(cbMetode);

        panelForm.add(new JLabel("Tanggal Pembayaran"));
        panelForm.add(txtTanggal);

        // Tombol
        JButton btnBayar = new JButton("Simpan Pembayaran");
        JButton btnHapus = new JButton("Hapus Pembayaran");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel panelTombol = new JPanel(new FlowLayout());

        panelTombol.add(btnBayar);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        // Tabel pembayaran
        modelTabel = new DefaultTableModel(
                new String[]{
                        "ID Pembayaran",
                        "ID Pesanan",
                        "Jumlah Bayar",
                        "Metode",
                        "Tanggal"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPembayaran = new JTable(modelTabel);

        tabelPembayaran.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabelPembayaran);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Daftar Pembayaran")
        );

        JPanel panelIsi = new JPanel(new BorderLayout(10, 10));
        panelIsi.add(panelAtas, BorderLayout.NORTH);
        panelIsi.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelIsi, BorderLayout.CENTER);

        add(panelUtama);

        // Event tombol
        btnBayar.addActionListener(e -> simpanPembayaran());
        btnHapus.addActionListener(e -> hapusPembayaran());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        // Event pilihan pesanan
        cbPesanan.addActionListener(e -> pilihPesanan());

        // Event pilih tabel
        tabelPembayaran.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        pilihDataTabel();
                    }
                });
    }

    // Memuat pesanan yang belum dibayar
    private void muatPesanan() {

        cbPesanan.removeAllItems();

        List<Pesanan> daftar = pesananService.tampilPesanan();

        for (Pesanan p : daftar) {

            if (!pembayaranService.pesananSudahDibayar(
                    p.getIdPesanan())) {

                cbPesanan.addItem(
                        p.getIdPesanan() + " - Rp " +
                                String.format("%.0f", p.getTotalHarga())
                );
            }
        }

        pilihPesanan();
    }

    // Mengambil ID pesanan
    private int ambilIdPesanan() {

        String pilihan = (String) cbPesanan.getSelectedItem();

        if (pilihan == null) {
            return -1;
        }

        return Integer.parseInt(pilihan.split(" - ")[0]);
    }

    // Menampilkan jumlah tagihan
    private void pilihPesanan() {

        int idPesanan = ambilIdPesanan();

        if (idPesanan == -1) {
            txtJumlahBayar.setText("");
            return;
        }

        for (Pesanan p : pesananService.tampilPesanan()) {

            if (p.getIdPesanan() == idPesanan) {

                txtJumlahBayar.setText(
                        String.format("%.0f", p.getTotalHarga())
                );

                return;
            }
        }

        txtJumlahBayar.setText("");
    }

    // Menyimpan pembayaran
    private void simpanPembayaran() {

        int idPesanan = ambilIdPesanan();

        if (idPesanan == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada pesanan yang belum dibayar!"
            );
            return;
        }

        if (pembayaranService.pesananSudahDibayar(idPesanan)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pesanan ini sudah dibayar!"
            );
            muatPesanan();
            return;
        }

        try {

            LocalDate tanggal = LocalDate.parse(
                    txtTanggal.getText().trim()
            );

            double jumlahBayar = Double.parseDouble(
                    txtJumlahBayar.getText().trim()
            );

            if (jumlahBayar <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Jumlah pembayaran harus lebih dari 0!"
                );
                return;
            }

            Pembayaran pembayaran = new Pembayaran(
                    0,
                    idPesanan,
                    jumlahBayar,
                    cbMetode.getSelectedItem().toString(),
                    tanggal.toString()
            );

            if (pembayaranService.tambahPembayaran(pembayaran)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran berhasil disimpan!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menyimpan pembayaran!"
                );
            }

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal salah! Gunakan YYYY-MM-DD."
            );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah pembayaran tidak valid!"
            );
        }
    }

    // Menampilkan data pembayaran
    private void tampilkanData() {

        modelTabel.setRowCount(0);

        List<Pembayaran> daftar =
                pembayaranService.tampilPembayaran();

        for (Pembayaran p : daftar) {

            modelTabel.addRow(new Object[]{
                    p.getIdPembayaran(),
                    p.getIdPesanan(),
                    String.format("%.0f", p.getJumlahBayar()),
                    p.getMetodePembayaran(),
                    p.getTanggalBayar()
            });
        }
    }

    // Memilih data pembayaran
    private void pilihDataTabel() {

        int baris = tabelPembayaran.getSelectedRow();

        if (baris != -1) {

            idTerpilih = Integer.parseInt(
                    modelTabel.getValueAt(baris, 0).toString()
            );
        }
    }

    // Menghapus pembayaran
    private void hapusPembayaran() {

        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih pembayaran yang ingin dihapus!"
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus pembayaran ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            if (pembayaranService.hapusPembayaran(idTerpilih)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran berhasil dihapus!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menghapus pembayaran!"
                );
            }
        }
    }

    // Membersihkan form
    private void bersihkanForm() {

        idTerpilih = -1;

        txtTanggal.setText(
                LocalDate.now().toString()
        );

        cbMetode.setSelectedIndex(0);

        tabelPembayaran.clearSelection();

        // Memuat ulang pesanan yang belum dibayar
        muatPesanan();
    }
}