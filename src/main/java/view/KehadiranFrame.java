package view;

import dao.KehadiranDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;

public class KehadiranFrame extends JFrame {

    private final KehadiranDAO dao = new KehadiranDAO();
    private final List<Integer> pendaftaranIds = new ArrayList<Integer>();
    private int selectedId = -1;

    private JComboBox<String> cmbPendaftaran;
    private JSpinner spnPertemuan;
    private JTextField txtTanggal;
    private JComboBox<String> cmbStatus;
    private JTextField txtKeterangan;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JTable tblKehadiran;

    public KehadiranFrame() {
        initUI();
        setLocationRelativeTo(null);
        loadPendaftaran();
        loadTable();
        clearForm();
    }

    private void initUI() {
        setTitle("Kehadiran - SIKURSUS Desktop");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(820, 560);

        // ===== Panel form =====
        cmbPendaftaran = new JComboBox<String>();
        spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        txtTanggal = new JTextField(12);
        cmbStatus = new JComboBox<String>(
                new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"});
        txtKeterangan = new JTextField(25);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Kehadiran"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        tambahBaris(form, c, 0, "Peserta/Pendaftaran", cmbPendaftaran);
        tambahBaris(form, c, 1, "Pertemuan ke-", spnPertemuan);
        tambahBaris(form, c, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        tambahBaris(form, c, 3, "Status", cmbStatus);
        tambahBaris(form, c, 4, "Keterangan", txtKeterangan);

        // ===== Tombol =====
        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        // ===== Tabel =====
        tblKehadiran = new JTable(new DefaultTableModel(
                new Object[]{"ID", "Peserta", "Pertemuan", "Tanggal",
                    "Status", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });
        JScrollPane scroll = new JScrollPane(tblKehadiran);

        // ===== Susun frame =====
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(atas, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);

        // ===== Event tombol =====
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> clearForm());
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, int row,
            String label, java.awt.Component input) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(input, c);
    }

    // ===== Data =====
    private void loadPendaftaran() {
        try {
            cmbPendaftaran.removeAllItems();
            pendaftaranIds.clear();
            for (Object[] o : dao.findPendaftaranOptions()) {
                pendaftaranIds.add((Integer) o[0]);
                cmbPendaftaran.addItem((String) o[1]);
            }
        } catch (SQLException ex) {
            tampilError(ex);
        }
    }

    private void loadTable() {
        DefaultTableModel m = (DefaultTableModel) tblKehadiran.getModel();
        m.setRowCount(0);
        try {
            for (Kehadiran k : dao.findAll()) {
                m.addRow(new Object[]{
                    k.getIdKehadiran(), k.getNamaPeserta(), k.getPertemuan(),
                    k.getTanggal(), k.getStatus(), k.getKeterangan()});
            }
        } catch (SQLException ex) {
            tampilError(ex);
        }
    }

    private void clearForm() {
        selectedId = -1;
        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        spnPertemuan.setValue(1);
        txtTanggal.setText(new java.sql.Date(System.currentTimeMillis()).toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        tblKehadiran.clearSelection();
    }

    private void pilihBaris() {
        int row = tblKehadiran.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = (Integer) tblKehadiran.getValueAt(row, 0);
        try {
            for (Kehadiran k : dao.findAll()) {
                if (k.getIdKehadiran() == selectedId) {
                    int idx = pendaftaranIds.indexOf(k.getIdPendaftaran());
                    if (idx >= 0) {
                        cmbPendaftaran.setSelectedIndex(idx);
                    }
                    spnPertemuan.setValue(k.getPertemuan());
                    txtTanggal.setText(String.valueOf(k.getTanggal()));
                    cmbStatus.setSelectedItem(k.getStatus());
                    txtKeterangan.setText(
                            k.getKeterangan() == null ? "" : k.getKeterangan());
                    break;
                }
            }
        } catch (SQLException ex) {
            tampilError(ex);
        }
    }

    private Kehadiran getFormData() {
        int idx = cmbPendaftaran.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Pilih peserta/pendaftaran.");
            return null;
        }
        java.sql.Date tgl;
        try {
            tgl = java.sql.Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal harus yyyy-MM-dd, contoh 2026-11-25.");
            return null;
        }
        Kehadiran k = new Kehadiran();
        k.setIdKehadiran(selectedId);
        k.setIdPendaftaran(pendaftaranIds.get(idx));
        k.setPertemuan(((Number) spnPertemuan.getValue()).intValue());
        k.setTanggal(tgl);
        k.setStatus((String) cmbStatus.getSelectedItem());
        k.setKeterangan(txtKeterangan.getText().trim());
        return k;
    }

    // ===== Aksi tombol =====
    private void simpan() {
        Kehadiran k = getFormData();
        if (k == null) {
            return;
        }
        try {
            dao.insert(k);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Data kehadiran disimpan.");
        } catch (SQLException ex) {
            tampilError(ex);
        }
    }

    private void ubah() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel dulu.");
            return;
        }
        Kehadiran k = getFormData();
        if (k == null) {
            return;
        }
        try {
            dao.update(k);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Data kehadiran diubah.");
        } catch (SQLException ex) {
            tampilError(ex);
        }
    }

    private void hapus() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel dulu.");
            return;
        }
        int p = JOptionPane.showConfirmDialog(this, "Hapus data ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (p == JOptionPane.YES_OPTION) {
            try {
                dao.delete(selectedId);
                loadTable();
                clearForm();
            } catch (SQLException ex) {
                tampilError(ex);
            }
        }
    }

    private void tampilError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Kesalahan database: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}