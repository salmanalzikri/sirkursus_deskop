package model;

import java.sql.Date;

public class Kehadiran {
    private int idKehadiran;
    private int idPendaftaran;
    private int pertemuan;
    private Date tanggal;
    private String status;
    private String keterangan;
    private String namaPeserta; // untuk tampilan tabel (hasil JOIN)

    public Kehadiran() {}

    public Kehadiran(int idKehadiran, int idPendaftaran, int pertemuan,
            Date tanggal, String status, String keterangan) {
        this.idKehadiran = idKehadiran;
        this.idPendaftaran = idPendaftaran;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan;
    }

    public int getIdKehadiran() { return idKehadiran; }
    public void setIdKehadiran(int v) { this.idKehadiran = v; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int v) { this.idPendaftaran = v; }
    public int getPertemuan() { return pertemuan; }
    public void setPertemuan(int v) { this.pertemuan = v; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date v) { this.tanggal = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String v) { this.keterangan = v; }
    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String v) { this.namaPeserta = v; }
}