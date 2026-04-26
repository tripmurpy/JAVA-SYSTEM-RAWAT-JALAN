package model;

public class Dokter {
    private String idDokter;
    private String nama;
    private String spesialisasi;
    private String hariPraktek;
    private String jamPraktek;

    public Dokter() {}

    public Dokter(String idDokter, String nama, String spesialisasi, String hariPraktek, String jamPraktek) {
        this.idDokter = idDokter;
        this.nama = nama;
        this.spesialisasi = spesialisasi;
        this.hariPraktek = hariPraktek;
        this.jamPraktek = jamPraktek;
    }

    public String getIdDokter() {
        return idDokter;
    }

    public void setIdDokter(String idDokter) {
        this.idDokter = idDokter;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    public String getHariPraktek() {
        return hariPraktek;
    }

    public void setHariPraktek(String hariPraktek) {
        this.hariPraktek = hariPraktek;
    }

    public String getJamPraktek() {
        return jamPraktek;
    }

    public void setJamPraktek(String jamPraktek) {
        this.jamPraktek = jamPraktek;
    }
}
