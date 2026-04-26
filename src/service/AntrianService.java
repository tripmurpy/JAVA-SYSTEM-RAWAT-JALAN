package service;

import java.util.Calendar;
import java.util.Vector;
import model.Antrian;
import model.Pasien;
import model.Dokter;
import storage.AntrianStorage;
import storage.PasienStorage;
import storage.DokterStorage;

public class AntrianService {
    private AntrianStorage antrianStorage;
    private PasienStorage pasienStorage;
    private DokterStorage dokterStorage;

    public AntrianService() {
        this.antrianStorage = new AntrianStorage();
        this.pasienStorage = new PasienStorage();
        this.dokterStorage = new DokterStorage();
    }

    /**
     * Buat antrian baru.
     * Auto-generate: idAntrian, tanggal, noUrut, status = "Menunggu"
     */
    public Antrian buatAntrian(Pasien pasien, Dokter dokter) {
        String idAntrian = "ANT-" + System.currentTimeMillis();
        String tanggal = getTanggalHariIni();
        int noUrut = hitungNoUrutHariIni(tanggal);
        String status = "Menunggu";

        Antrian antrian = new Antrian(idAntrian, pasien, dokter, tanggal, noUrut, status);
        antrianStorage.simpan(antrian);
        return antrian;
    }

    /**
     * Ambil semua antrian dengan Pasien & Dokter ter-resolve penuh.
     */
    public Vector ambilSemuaAntrian() {
        Vector daftar = antrianStorage.ambilSemua();
        for (int i = 0; i < daftar.size(); i++) {
            Antrian a = (Antrian) daftar.elementAt(i);
            // Resolve stub Pasien → objek penuh
            Pasien pasienLengkap = pasienStorage.ambilById(a.getPasien().getIdPasien());
            if (pasienLengkap != null) {
                a.setPasien(pasienLengkap);
            }
            // Resolve stub Dokter → objek penuh
            Dokter dokterLengkap = dokterStorage.ambilById(a.getDokter().getIdDokter());
            if (dokterLengkap != null) {
                a.setDokter(dokterLengkap);
            }
        }
        return daftar;
    }

    /**
     * Ubah status antrian berdasarkan ID.
     */
    public void ubahStatus(String idAntrian, String statusBaru) {
        Vector semua = antrianStorage.ambilSemua();
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if (a.getIdAntrian().equals(idAntrian)) {
                a.setStatus(statusBaru);
                antrianStorage.update(a);
                break;
            }
        }
    }

    /**
     * Hitung nomor urut berikutnya untuk hari ini.
     */
    private int hitungNoUrutHariIni(String tanggalHariIni) {
        Vector semua = antrianStorage.ambilSemua();
        int count = 0;
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if (a.getTanggal().equals(tanggalHariIni)) {
                count++;
            }
        }
        return count + 1;
    }

    private String getTanggalHariIni() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        return year + "-" + pad(month) + "-" + pad(day);
    }

    private String pad(int n) {
        return n < 10 ? "0" + n : String.valueOf(n);
    }
}
