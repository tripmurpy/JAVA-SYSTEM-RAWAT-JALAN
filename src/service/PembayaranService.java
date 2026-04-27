package service;

import java.util.Vector;
import model.Pembayaran;
import model.HasilPeriksa;
import model.Antrian;
import storage.PembayaranStorage;

/**
 * Service layer for payment operations.
 * Handles creating, updating, and querying payments.
 */
public class PembayaranService {
    private PembayaranStorage storage;

    public PembayaranService() {
        this.storage = new PembayaranStorage();
    }

    /**
     * Create a new payment for an antrian.
     * Default: Belum Bayar, no method selected.
     */
    public Pembayaran buatPembayaran(Antrian antrian, double totalBiaya) {
        String idPembayaran = "PAY-" + System.currentTimeMillis();

        HasilPeriksa hp = new HasilPeriksa();
        hp.setIdHasil("HP-" + idPembayaran);
        hp.setAntrian(antrian);
        hp.setDiagnosa("-");
        hp.setResepObat("-");

        Pembayaran p = new Pembayaran(idPembayaran, hp, totalBiaya, "Belum Dipilih", false);
        storage.simpan(p);
        return p;
    }

    /**
     * Update payment method and mark as lunas.
     */
    public void bayar(String idPembayaran, String metodePembayaran) {
        Pembayaran p = storage.ambilById(idPembayaran);
        if (p != null) {
            p.setMetodePembayaran(metodePembayaran);
            p.setStatusLunas(true);
            storage.update(p);
        }
    }

    /**
     * Update payment status (lunas / belum).
     */
    public void ubahStatus(String idPembayaran, boolean lunas) {
        Pembayaran p = storage.ambilById(idPembayaran);
        if (p != null) {
            p.setStatusLunas(lunas);
            storage.update(p);
        }
    }

    /**
     * Get payment by antrian ID.
     */
    public Pembayaran ambilByAntrianId(String idAntrian) {
        return storage.ambilByAntrianId(idAntrian);
    }

    /**
     * Get all payments.
     */
    public Vector ambilSemua() {
        return storage.ambilSemua();
    }

    /**
     * Get payment by ID.
     */
    public Pembayaran ambilById(String idPembayaran) {
        return storage.ambilById(idPembayaran);
    }

    /**
     * Generate default biaya based on poli type.
     */
    public static double hitungBiaya(String poli) {
        if ("Umum".equals(poli)) return 150000;
        if ("Gigi".equals(poli)) return 250000;
        if ("Anak".equals(poli)) return 175000;
        if ("Kandungan".equals(poli)) return 300000;
        return 150000;
    }

    /**
     * Format rupiah display.
     */
    public static String formatRupiah(double amount) {
        long rounded = (long) amount;
        String s = String.valueOf(rounded);
        StringBuffer result = new StringBuffer();
        int count = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            result.insert(0, s.charAt(i));
            count++;
            if (count % 3 == 0 && i > 0) {
                result.insert(0, '.');
            }
        }
        return "Rp " + result.toString();
    }
}
