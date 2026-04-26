package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Pasien;
import model.Antrian;
import service.AntrianService;
import storage.PasienStorage;

/**
 * Check queue status — patient picks their name,
 * then sees their queue info beautifully.
 */
public class PasienCekAntrianForm extends List implements CommandListener {

    private Command cmdKembali;
    private Vector daftarPasien;

    public PasienCekAntrianForm() {
        super("Siapa Anda?", List.IMPLICIT);

        setTicker(new Ticker("Pilih nama Anda untuk melihat antrian"));

        PasienStorage storage = new PasienStorage();
        daftarPasien = storage.ambilSemua();

        for (int i = 0; i < daftarPasien.size(); i++) {
            Pasien p = (Pasien) daftarPasien.elementAt(i);
            append(p.getNama(), null);
        }

        cmdKembali = new Command("Kembali", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == List.SELECT_COMMAND) {
            int idx = getSelectedIndex();
            if (idx >= 0 && idx < daftarPasien.size()) {
                Pasien pasien = (Pasien) daftarPasien.elementAt(idx);
                tampilkanAntrian(pasien);
            }
        } else if (c == cmdKembali) {
            ScreenManager.show(new PasienMenuForm());
        }
    }

    private void tampilkanAntrian(Pasien pasien) {
        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();

        // Find this patient's active queue (not Selesai)
        Antrian found = null;
        int posisi = 0;
        int totalMenunggu = 0;

        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Menunggu".equals(a.getStatus())) {
                totalMenunggu++;
            }
            if (a.getPasien().getIdPasien().equals(pasien.getIdPasien())) {
                if (!"Selesai".equals(a.getStatus())) {
                    found = a;
                    if ("Menunggu".equals(a.getStatus())) {
                        posisi = totalMenunggu;
                    }
                }
            }
        }

        if (found == null) {
            // No active queue
            Alert info = new Alert("Tidak Ada Antrian");
            info.setString(
                "Hai " + pasien.getNama() + ",\n\n"
              + "Anda belum terdaftar dalam\n"
              + "antrian hari ini.\n\n"
              + "Silakan pilih 'Daftar Antrian'\n"
              + "dari menu utama.");
            info.setType(AlertType.INFO);
            info.setTimeout(Alert.FOREVER);
            ScreenManager.showAlert(info, new PasienMenuForm());
            return;
        }

        // Show status beautifully
        ScreenManager.show(new PasienStatusForm(found, pasien, posisi, totalMenunggu));
    }
}
