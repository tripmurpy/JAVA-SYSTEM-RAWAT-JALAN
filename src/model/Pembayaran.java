package model;

public class Pembayaran {
    private String idPembayaran;
    private HasilPeriksa hasilPeriksa;
    private double totalBiaya;
    private String metodePembayaran;
    private boolean statusLunas;

    public Pembayaran() {}

    public Pembayaran(String idPembayaran, HasilPeriksa hasilPeriksa, double totalBiaya, String metodePembayaran, boolean statusLunas) {
        this.idPembayaran = idPembayaran;
        this.hasilPeriksa = hasilPeriksa;
        this.totalBiaya = totalBiaya;
        this.metodePembayaran = metodePembayaran;
        this.statusLunas = statusLunas;
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(String idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public HasilPeriksa getHasilPeriksa() {
        return hasilPeriksa;
    }

    public void setHasilPeriksa(HasilPeriksa hasilPeriksa) {
        this.hasilPeriksa = hasilPeriksa;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public boolean isStatusLunas() {
        return statusLunas;
    }

    public void setStatusLunas(boolean statusLunas) {
        this.statusLunas = statusLunas;
    }
}
