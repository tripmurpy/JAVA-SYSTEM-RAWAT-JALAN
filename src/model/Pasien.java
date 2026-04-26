package model;

public class Pasien {
    private String idPasien;
    private String nama;
    private String noTelepon;
    private String alamat;
    private String tanggalLahir;
    private String riwayatAlergi;
    private String golonganDarah;

    public Pasien() {}

    public Pasien(String idPasien, String nama, String noTelepon, String alamat, String tanggalLahir, String riwayatAlergi, String golonganDarah) {
        this.idPasien = idPasien;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
        this.tanggalLahir = tanggalLahir;
        this.riwayatAlergi = riwayatAlergi;
        this.golonganDarah = golonganDarah;
    }

    public String getIdPasien() {
        return idPasien;
    }

    public void setIdPasien(String idPasien) {
        this.idPasien = idPasien;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(String tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getRiwayatAlergi() {
        return riwayatAlergi;
    }

    public void setRiwayatAlergi(String riwayatAlergi) {
        this.riwayatAlergi = riwayatAlergi;
    }

    public String getGolonganDarah() {
        return golonganDarah;
    }

    public void setGolonganDarah(String golonganDarah) {
        this.golonganDarah = golonganDarah;
    }
}
