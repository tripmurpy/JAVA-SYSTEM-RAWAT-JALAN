package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Pasien;
import storage.PasienStorage;

/**
 * Step 1: Pilih Identitas — matches Stitch style.
 * Clean bordered list with patient names.
 */
public class PasienDaftarStep1 extends List implements CommandListener {

    private Command cmdKembali;
    private Vector daftarPasien;

    public PasienDaftarStep1() {
        super("Siapa Anda?", List.IMPLICIT);

        setTicker(new Ticker("Langkah 1 dari 2 - Pilih identitas Anda"));

        PasienStorage storage = new PasienStorage();
        daftarPasien = storage.ambilSemua();

        for (int i = 0; i < daftarPasien.size(); i++) {
            Pasien p = (Pasien) daftarPasien.elementAt(i);
            append((i + 1) + ". " + p.getNama(), null);
        }

        cmdKembali = new Command("Batal", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == List.SELECT_COMMAND) {
            int idx = getSelectedIndex();
            if (idx >= 0 && idx < daftarPasien.size()) {
                Pasien pasien = (Pasien) daftarPasien.elementAt(idx);
                ScreenManager.show(new PasienDaftarStep2(pasien));
            }
        } else if (c == cmdKembali) {
            ScreenManager.show(new PasienMenuForm());
        }
    }
}
