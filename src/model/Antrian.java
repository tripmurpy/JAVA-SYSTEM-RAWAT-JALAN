package model;

public class Antrian {
    private String idAntrian;
    private Pasien pasien;
    private Dokter dokter;
    private String tanggal;
    private int noUrut;
    private String status;

    public Antrian() {}

    public Antrian(String idAntrian, Pasien pasien, Dokter dokter, String tanggal, int noUrut, String status) {
        this.idAntrian = idAntrian;
        this.pasien = pasien;
        this.dokter = dokter;
        this.tanggal = tanggal;
        this.noUrut = noUrut;
        this.status = status;
    }

    public String getIdAntrian() {
        return idAntrian;
    }

    public void setIdAntrian(String idAntrian) {
        this.idAntrian = idAntrian;
    }

    public Pasien getPasien() {
        return pasien;
    }

    public void setPasien(Pasien pasien) {
        this.pasien = pasien;
    }

    public Dokter getDokter() {
        return dokter;
    }

    public void setDokter(Dokter dokter) {
        this.dokter = dokter;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public int getNoUrut() {
        return noUrut;
    }

    public void setNoUrut(int noUrut) {
        this.noUrut = noUrut;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
