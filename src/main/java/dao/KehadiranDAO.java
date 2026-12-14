package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

public class KehadiranDAO {

    public List<Kehadiran> findAll() throws SQLException {
        String sql = "SELECT k.id_kehadiran, k.id_pendaftaran, k.pertemuan, "
                + "k.tanggal, k.status, k.keterangan, "
                + "CONCAT(ps.nim, ' - ', ps.nama) AS nama_peserta "
                + "FROM kehadiran k "
                + "JOIN pendaftaran p ON p.id_pendaftaran = k.id_pendaftaran "
                + "JOIN peserta ps ON ps.id_peserta = p.id_peserta "
                + "ORDER BY k.tanggal DESC, k.id_kehadiran DESC";
        List<Kehadiran> list = new ArrayList<Kehadiran>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kehadiran k = new Kehadiran(
                        rs.getInt("id_kehadiran"),
                        rs.getInt("id_pendaftaran"),
                        rs.getInt("pertemuan"),
                        rs.getDate("tanggal"),
                        rs.getString("status"),
                        rs.getString("keterangan"));
                k.setNamaPeserta(rs.getString("nama_peserta"));
                list.add(k);
            }
        }
        return list;
    }

    public void insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran"
                + "(id_pendaftaran,pertemuan,tanggal,status,keterangan) "
                + "VALUES (?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.executeUpdate();
        }
    }

    public void update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, "
                + "tanggal=?, status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getIdKehadiran());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Isi combo Peserta/Pendaftaran: baris [id_pendaftaran, label]
    public List<Object[]> findPendaftaranOptions() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, CONCAT(ps.nim, ' - ', ps.nama) AS label "
                + "FROM pendaftaran p "
                + "JOIN peserta ps ON ps.id_peserta = p.id_peserta "
                + "ORDER BY ps.nama";
        List<Object[]> list = new ArrayList<Object[]>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getInt(1), rs.getString(2)});
            }
        }
        return list;
    }
}