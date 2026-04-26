package model;

public class HasilPeriksa {
    private String idHasil;
    private Antrian antrian;
    private String diagnosa;
    private String resepObat;

    public HasilPeriksa() {}

    public HasilPeriksa(String idHasil, Antrian antrian, String diagnosa, String resepObat) {
        this.idHasil = idHasil;
        this.antrian = antrian;
        this.diagnosa = diagnosa;
        this.resepObat = resepObat;
    }

    public String getIdHasil() {
        return idHasil;
    }

    public void setIdHasil(String idHasil) {
        this.idHasil = idHasil;
    }

    public Antrian getAntrian() {
        return antrian;
    }

    public void setAntrian(Antrian antrian) {
        this.antrian = antrian;
    }

    public String getDiagnosa() {
        return diagnosa;
    }

    public void setDiagnosa(String diagnosa) {
        this.diagnosa = diagnosa;
    }

    public String getResepObat() {
        return resepObat;
    }

    public void setResepObat(String resepObat) {
        this.resepObat = resepObat;
    }
}
