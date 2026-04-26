package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Pasien;
import model.Dokter;
import model.Antrian;
import service.AntrianService;
import storage.DokterStorage;

/**
 * Step 2: Pilih dokter.
 * After selection → instant confirmation with queue number.
 */
public class PasienDaftarStep2 extends List implements CommandListener {

    private Command cmdKembali;
    private Pasien pasien;
    private Vector daftarDokter;

    public PasienDaftarStep2(Pasien pasien) {
        super("Pilih Dokter", List.IMPLICIT);

        this.pasien = pasien;
        setTicker(new Ticker("Langkah 2 dari 2 — Hai, " + pasien.getNama() + "!"));

        DokterStorage storage = new DokterStorage();
        daftarDokter = storage.ambilSemua();

        for (int i = 0; i < daftarDokter.size(); i++) {
            Dokter d = (Dokter) daftarDokter.elementAt(i);
            append(d.getNama() + " — " + d.getSpesialisasi(), null);
        }

        cmdKembali = new Command("Kembali", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == List.SELECT_COMMAND) {
            int idx = getSelectedIndex();
            if (idx >= 0 && idx < daftarDokter.size()) {
                Dokter dokter = (Dokter) daftarDokter.elementAt(idx);

                AntrianService svc = new AntrianService();
                Antrian antrian = svc.buatAntrian(pasien, dokter);

                // Show beautiful confirmation
                ScreenManager.show(new PasienKonfirmasiForm(antrian, pasien, dokter));
            }
        } else if (c == cmdKembali) {
            ScreenManager.show(new PasienDaftarStep1());
        }
    }
}
