package src;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

// interface
interface Aksi {
    void tambah();
    void update();
    void hapus();
    void pesan();
}

// abstract class
abstract class DataJuice extends JFrame {
    abstract void tampilkanData();
}
class JuiceBar extends DataJuice implements Aksi {
    private static final String[] MENU_NAMA = {
        "Mango Sunset",
        "Berry Breeze",
        "Fresh Orange"
    };
    private static final int[] MENU_HARGA = {15000, 18000, 12000};

    private static final Color WARNA_HEADER = new Color(235, 118, 36);
    private static final Color WARNA_LATAR = new Color(255, 249, 242);
    private static final Color WARNA_SIMPAN = new Color(46, 160, 67);
    private static final Color WARNA_UPDATE = new Color(33, 136, 255);
    private static final Color WARNA_HAPUS = new Color(215, 58, 73);
    private static final Color WARNA_PESAN = new Color(235, 118, 36);

    private final JTextField txtNama = new JTextField();
    private final JTextField txtJumlah = new JTextField();
    private final JComboBox<String> cmbVarian = new JComboBox<>(new String[]{
        "Mango Sunset - Rp 15.000",
        "Berry Breeze - Rp 18.000",
        "Fresh Orange - Rp 12.000"
    });

    private final JButton btnTambah = buatTombol("Tambah", WARNA_SIMPAN);
    private final JButton btnUpdate = buatTombol("Update", WARNA_UPDATE);
    private final JButton btnHapus = buatTombol("Hapus", WARNA_HAPUS);
    private final JButton btnPesan = buatTombol("Konfirmasi Pesan", WARNA_PESAN);
    private final JButton btnRefresh = buatTombol("Refresh", new Color(108, 117, 125));

    private final JLabel lblStatus = new JLabel("Status: Ready");
    private final JLabel lblTotal = new JLabel("Total Menunggu: Rp 0");

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Pemesan", "Menu Jus", "Jumlah", "Subtotal", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private final PesananDAO dao = new PesananDAO();
    private int selectedId = -1;

    JuiceBar() {
        setTitle("Juice Bar POS — Thread & MySQL");
        setSize(720, 520);
        setMinimumSize(new Dimension(640, 460));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(WARNA_LATAR);

        // Header Banner
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WARNA_HEADER);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("FRESH JUICE BAR");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Pemesanan • MySQL CRUD • Thread + Swing");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(255, 240, 225));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        // Content Wrapper
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 16, 12, 16));

        // Form Input
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(235, 220, 205)),
            new EmptyBorder(12, 14, 12, 14)
        ));

        formPanel.add(new JLabel("Nama Pemesan"));
        formPanel.add(txtNama);
        formPanel.add(new JLabel("Varian Jus"));
        formPanel.add(cmbVarian);
        formPanel.add(new JLabel("Jumlah Gelas"));
        formPanel.add(txtJumlah);

        // Panel Tombol
        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tombolPanel.setOpaque(false);
        tombolPanel.add(btnTambah);
        tombolPanel.add(btnUpdate);
        tombolPanel.add(btnHapus);
        tombolPanel.add(btnPesan);
        tombolPanel.add(btnRefresh);

        JPanel topSection = new JPanel(new BorderLayout(0, 6));
        topSection.setOpaque(false);
        topSection.add(formPanel, BorderLayout.CENTER);
        topSection.add(tombolPanel, BorderLayout.SOUTH);

        // Styling Tabel
        tabel.setRowHeight(26);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(235, 220, 205)));

        // Footer (Status + Total)
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(4, 2, 0, 2));

        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblStatus.setForeground(new Color(90, 90, 90));

        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setForeground(WARNA_HEADER);

        footer.add(lblStatus, BorderLayout.WEST);
        footer.add(lblTotal, BorderLayout.EAST);

        content.add(topSection, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);

        root.add(content, BorderLayout.CENTER);
        add(root);

        // Pilih baris tabel -> isi form otomatis untuk Update / Hapus
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tabel.getSelectedRow();
            if (row >= 0) {
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 1).toString());
                String menuTabel = model.getValueAt(row, 2).toString();
                for (int i = 0; i < MENU_NAMA.length; i++) {
                    if (MENU_NAMA[i].equals(menuTabel)) {
                        cmbVarian.setSelectedIndex(i);
                        break;
                    }
                }
                txtJumlah.setText(model.getValueAt(row, 3).toString());
            }
        });

        // Event Listener
        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnPesan.addActionListener(e -> pesan());
        btnRefresh.addActionListener(e -> tampilkanData());

        setVisible(true);
        tampilkanData();
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton btn = new JButton(teks);
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void setBusy(boolean busy, String statusText) {
        btnTambah.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnHapus.setEnabled(!busy);
        btnPesan.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        lblStatus.setText("Status: " + statusText);
    }

    private Pesanan bacaForm(int id) {
        String pemesan = txtNama.getText().trim();
        String jumlahText = txtJumlah.getText().trim();

        if (pemesan.isEmpty() || jumlahText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pemesan dan jumlah gelas wajib diisi!");
            return null;
        }

        int jml;
        try {
            jml = Integer.parseInt(jumlahText);
            if (jml <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah gelas harus lebih dari 0!");
                return null;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah gelas harus berupa angka!");
            return null;
        }

        int idx = cmbVarian.getSelectedIndex();
        int subtotal = MENU_HARGA[idx] * jml;
        return new Pesanan(id, pemesan, MENU_NAMA[idx], jml, subtotal, "Menunggu");
    }

    private void isiTabel(List<Pesanan> list) {
        model.setRowCount(0);
        int totalMenunggu = 0;

        for (Pesanan p : list) {
            model.addRow(new Object[]{
                p.getId(),
                p.getPemesan(),
                p.getMenu(),
                p.getJumlah(),
                formatRupiah(p.getSubtotal()),
                p.getStatus()
            });
            if ("Menunggu".equalsIgnoreCase(p.getStatus())) {
                totalMenunggu += p.getSubtotal();
            }
        }
        lblTotal.setText("Total Menunggu: " + formatRupiah(totalMenunggu));
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        txtJumlah.setText("");
        cmbVarian.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private String formatRupiah(int nilai) {
        return "Rp " + String.format("%,d", nilai).replace(',', '.');
    }

    // READ DB on thread -> UI
    @Override
    public void tampilkanData() {
        setBusy(true, "Loading...");
        new Thread(() -> {
            try {
                List<Pesanan> list = dao.getAllPesanan();
                SwingUtilities.invokeLater(() -> {
                    isiTabel(list);
                    setBusy(false, "Ready (" + list.size() + " pesanan)");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
                });
            }
        }).start();
    }

    // CREATE disable tombol -> "Saving..." -> thread"
    @Override
    public void tambah() {
        Pesanan p = bacaForm(0);
        if (p == null) return;
        setBusy(true, "Saving...");
        new Thread(() -> {
            try {
                Thread.sleep(600); // opsional: agar label "Saving..." sempat terlihat
                int newId = dao.tambahPesanan(p);
                List<Pesanan> list = dao.getAllPesanan();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(list);
                    resetForm();
                    setBusy(false, "Saved! (ID #" + newId + ")");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
                });
            }
        }).start();
    }

    // UPDATE disable tombol -> "Updating..." -> thread
    @Override
    public void update() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Klik baris pesanan di tabel terlebih dahulu!");
            return;
        }
        Pesanan p = bacaForm(selectedId);
        if (p == null) return;
        setBusy(true, "Updating...");
        new Thread(() -> {
            try {
                Thread.sleep(600);
                int affected = dao.updatePesanan(p);
                List<Pesanan> list = dao.getAllPesanan();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(list);
                    resetForm();
                    setBusy(false, affected > 0 ? "Updated!" : "Data tidak ditemukan");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
                });
            }
        }).start();
    }

    // DELETE disable tombol -> "Deleting..." -> thread
    @Override
    public void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Klik baris pesanan yang ingin dihapus!");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus pesanan ID #" + selectedId + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        int idHapus = selectedId;
        setBusy(true, "Deleting...");
        new Thread(() -> {
            try {
                Thread.sleep(600);
                int affected = dao.hapusPesanan(idHapus);
                List<Pesanan> list = dao.getAllPesanan();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(list);
                    resetForm();
                    setBusy(false, affected > 0 ? "Deleted!" : "Data tidak ditemukan");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage());
                });
            }
        }).start();
    }

    // KONFIRMASI PESANAN ubah semua status Menunggu -> Selesai
    @Override
    public void pesan() {
        setBusy(true, "Processing...");
        new Thread(() -> {
            try {
                Thread.sleep(600);
                int jumlahSelesai = dao.konfirmasiSemuaPesanan();
                List<Pesanan> list = dao.getAllPesanan();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(list);
                    setBusy(false, jumlahSelesai > 0
                        ? jumlahSelesai + " pesanan selesai!"
                        : "Tidak ada pesanan menunggu");
                    if (jumlahSelesai > 0) {
                        JOptionPane.showMessageDialog(
                            this,
                            "Terima kasih! " + jumlahSelesai + " pesanan dikonfirmasi selesai."
                        );
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Error");
                    JOptionPane.showMessageDialog(this, "Gagal konfirmasi: " + ex.getMessage());
                });
            }
        }).start();
    }
}
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(JuiceBar::new);
    }
}