package laundry.gui;

import laundry.model.Pelanggan;
import laundry.service.PelangganService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PelangganFrame extends JFrame {

    private JTextField txtNama;
    private JTextField txtTelepon;
    private JTextField txtAlamat;

    private JTable tabelPelanggan;
    private DefaultTableModel modelTabel;

    private final PelangganService service =
            new PelangganService();

    private int idTerpilih = -1;

    public PelangganFrame() {

        setTitle("Laundry Management System - Data Pelanggan");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel judul = new JLabel("MANAJEMEN DATA PELANGGAN");
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setHorizontalAlignment(SwingConstants.CENTER);

        panelUtama.add(judul, BorderLayout.NORTH);

        // Form input pelanggan
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 10));
        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Pelanggan")
        );

        txtNama = new JTextField();
        txtTelepon = new JTextField();
        txtAlamat = new JTextField();

        panelForm.add(new JLabel("Nama Pelanggan"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Nomor Telepon"));
        panelForm.add(txtTelepon);

        panelForm.add(new JLabel("Alamat"));
        panelForm.add(txtAlamat);

        // Tombol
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

        // Tabel pelanggan
        modelTabel = new DefaultTableModel(
                new String[]{
                        "ID", "Nama", "Nomor Telepon", "Alamat"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPelanggan = new JTable(modelTabel);
        tabelPelanggan.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabelPelanggan);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Daftar Pelanggan")
        );

        JPanel panelIsi = new JPanel(new BorderLayout(10, 10));
        panelIsi.add(panelAtas, BorderLayout.NORTH);
        panelIsi.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelIsi, BorderLayout.CENTER);

        add(panelUtama);

        // Event tombol
        btnTambah.addActionListener(e -> tambahData());

        btnEdit.addActionListener(e -> editData());

        btnHapus.addActionListener(e -> hapusData());

        btnBersihkan.addActionListener(e -> bersihkanForm());

        // Event ketika baris tabel dipilih
        tabelPelanggan.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        pilihData();
                    }
                });
    }

    // Menampilkan data dari database
    private void tampilkanData() {

        modelTabel.setRowCount(0);

        List<Pelanggan> daftar = service.tampilPelanggan();

        for (Pelanggan p : daftar) {

            modelTabel.addRow(new Object[]{
                    p.getIdPelanggan(),
                    p.getNama(),
                    p.getNoTelepon(),
                    p.getAlamat()
            });
        }
    }

    // Menambahkan pelanggan
    private void tambahData() {

        if (txtNama.getText().trim().isEmpty()
                || txtTelepon.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nama dan nomor telepon wajib diisi!"
            );

            return;
        }

        Pelanggan pelanggan = new Pelanggan(
                0,
                txtNama.getText().trim(),
                txtTelepon.getText().trim(),
                txtAlamat.getText().trim()
        );

        if (service.tambahPelanggan(pelanggan)) {

            JOptionPane.showMessageDialog(
                    this, "Pelanggan berhasil ditambahkan!"
            );

            tampilkanData();
            bersihkanForm();

        } else {

            JOptionPane.showMessageDialog(
                    this, "Gagal menambahkan pelanggan!"
            );
        }
    }

    // Memilih data dari tabel
    private void pilihData() {

        int baris = tabelPelanggan.getSelectedRow();

        if (baris != -1) {

            idTerpilih = Integer.parseInt(
                    modelTabel.getValueAt(baris, 0).toString()
            );

            txtNama.setText(
                    modelTabel.getValueAt(baris, 1).toString()
            );

            txtTelepon.setText(
                    modelTabel.getValueAt(baris, 2).toString()
            );

            txtAlamat.setText(
                    modelTabel.getValueAt(baris, 3).toString()
            );
        }
    }

    // Mengedit pelanggan
    private void editData() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this, "Pilih pelanggan yang ingin diedit!"
            );

            return;
        }

        if (txtNama.getText().trim().isEmpty()
                || txtTelepon.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Nama dan nomor telepon wajib diisi!"
            );

            return;
        }

        Pelanggan pelanggan = new Pelanggan(
                idTerpilih,
                txtNama.getText().trim(),
                txtTelepon.getText().trim(),
                txtAlamat.getText().trim()
        );

        if (service.ubahPelanggan(pelanggan)) {

            JOptionPane.showMessageDialog(
                    this, "Data pelanggan berhasil diubah!"
            );

            tampilkanData();
            bersihkanForm();

        } else {

            JOptionPane.showMessageDialog(
                    this, "Gagal mengubah data!"
            );
        }
    }

    // Menghapus pelanggan
    private void hapusData() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this, "Pilih pelanggan yang ingin dihapus!"
            );

            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus pelanggan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            if (service.hapusPelanggan(idTerpilih)) {

                JOptionPane.showMessageDialog(
                        this, "Pelanggan berhasil dihapus!"
                );

                tampilkanData();
                bersihkanForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menghapus. Pelanggan mungkin sudah "
                                + "memiliki transaksi."
                );
            }
        }
    }

    // Mengosongkan form
    private void bersihkanForm() {

        txtNama.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");

        idTerpilih = -1;
        tabelPelanggan.clearSelection();
    }
}