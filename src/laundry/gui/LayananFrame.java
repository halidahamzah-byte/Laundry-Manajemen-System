package laundry.gui;

import laundry.model.Layanan;
import laundry.service.LayananService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class LayananFrame extends JFrame {

    private JTextField txtNamaLayanan;
    private JTextField txtHarga;

    private JTable tabelLayanan;
    private DefaultTableModel modelTabel;

    private final LayananService service = new LayananService();

    private int idTerpilih = -1;

    public LayananFrame(String role) {

        setTitle("Laundry Management System - Data Layanan");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Pemeriksaan hak akses
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {

            JOptionPane.showMessageDialog(
                    null,
                    "Akses ditolak! Halaman ini khusus Admin.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            dispose();
            return;
        }

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel judul = new JLabel("MANAJEMEN LAYANAN LAUNDRY");
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setHorizontalAlignment(SwingConstants.CENTER);

        panelUtama.add(judul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 10));
        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Layanan")
        );

        txtNamaLayanan = new JTextField();
        txtHarga = new JTextField();

        panelForm.add(new JLabel("Nama Layanan"));
        panelForm.add(txtNamaLayanan);

        panelForm.add(new JLabel("Harga per Kg (Rp)"));
        panelForm.add(txtHarga);

        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel panelTombol = new JPanel(new FlowLayout());

        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        modelTabel = new DefaultTableModel(
                new String[]{"ID", "Nama Layanan", "Harga per Kg"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelLayanan = new JTable(modelTabel);
        tabelLayanan.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabelLayanan);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Daftar Layanan")
        );

        JPanel panelIsi = new JPanel(new BorderLayout(10, 10));
        panelIsi.add(panelAtas, BorderLayout.NORTH);
        panelIsi.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelIsi, BorderLayout.CENTER);

        add(panelUtama);

        btnTambah.addActionListener(e -> tambahData());
        btnEdit.addActionListener(e -> editData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tabelLayanan.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        pilihData();
                    }
                });
    }

    private void tampilkanData() {

        modelTabel.setRowCount(0);

        List<Layanan> daftar = service.tampilLayanan();

        NumberFormat formatAngka = NumberFormat.getIntegerInstance(
                Locale.forLanguageTag("id-ID")
        );

        for (Layanan l : daftar) {

            modelTabel.addRow(new Object[]{
                    l.getIdLayanan(),
                    l.getNamaLayanan(),
                    formatAngka.format(l.getHargaPerKg())
            });
        }
    }

    private double ambilHarga() {

        String hargaInput = txtHarga.getText().trim();

        if (!hargaInput.matches("[0-9]+")) {
            throw new NumberFormatException();
        }

        double harga = Double.parseDouble(hargaInput);

        if (harga <= 0) {
            throw new IllegalArgumentException(
                    "Harga harus lebih dari 0!"
            );
        }

        return harga;
    }

    private void tambahData() {

        if (txtNamaLayanan.getText().trim().isEmpty()
                || txtHarga.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Nama layanan dan harga wajib diisi!"
            );
            return;
        }

        try {

            double harga = ambilHarga();

            Layanan layanan = new Layanan(
                    0,
                    txtNamaLayanan.getText().trim(),
                    harga
            );

            if (service.tambahLayanan(layanan)) {

                JOptionPane.showMessageDialog(
                        this, "Layanan berhasil ditambahkan!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this, "Gagal menambahkan layanan!"
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Harga harus berupa angka bulat!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this, e.getMessage()
            );
        }
    }

    private void pilihData() {

        int baris = tabelLayanan.getSelectedRow();

        if (baris != -1) {

            idTerpilih = Integer.parseInt(
                    modelTabel.getValueAt(baris, 0).toString()
            );

            txtNamaLayanan.setText(
                    modelTabel.getValueAt(baris, 1).toString()
            );

            String harga = modelTabel.getValueAt(baris, 2)
                    .toString()
                    .replace(".", "")
                    .replace(",", "");

            txtHarga.setText(harga);
        }
    }

    private void editData() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this, "Pilih layanan yang ingin diedit!"
            );
            return;
        }

        if (txtNamaLayanan.getText().trim().isEmpty()
                || txtHarga.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Nama layanan dan harga wajib diisi!"
            );
            return;
        }

        try {

            double harga = ambilHarga();

            Layanan layanan = new Layanan(
                    idTerpilih,
                    txtNamaLayanan.getText().trim(),
                    harga
            );

            if (service.ubahLayanan(layanan)) {

                JOptionPane.showMessageDialog(
                        this, "Data layanan berhasil diubah!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this, "Gagal mengubah data layanan!"
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Harga harus berupa angka bulat!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this, e.getMessage()
            );
        }
    }

    private void hapusData() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this, "Pilih layanan yang ingin dihapus!"
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus layanan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            if (service.hapusLayanan(idTerpilih)) {

                JOptionPane.showMessageDialog(
                        this, "Layanan berhasil dihapus!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menghapus. Layanan mungkin sudah digunakan dalam pesanan."
                );
            }
        }
    }

    private void bersihkanForm() {

        txtNamaLayanan.setText("");
        txtHarga.setText("");

        idTerpilih = -1;
        tabelLayanan.clearSelection();
    }
}