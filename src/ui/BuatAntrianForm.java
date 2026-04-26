package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Pasien;
import model.Dokter;
import model.Antrian;
import service.AntrianService;
import storage.PasienStorage;
import storage.DokterStorage;

/**
 * Form pendaftaran antrian baru.
 * Step-by-step: Pilih pasien → Pilih dokter → Konfirmasi.
 */
public class BuatAntrianForm extends Form implements CommandListener {

    private ChoiceGroup cgPasien;
    private ChoiceGroup cgDokter;
    private Command cmdSimpan;
    private Command cmdKembali;
    private Vector daftarPasien;
    private Vector daftarDokter;
    private AntrianService antrianService;

    public BuatAntrianForm() {
        super("Pendaftaran Antrian");

        setTicker(new Ticker("Isi data pasien dan dokter, lalu tekan Simpan"));

        antrianService = new AntrianService();
        PasienStorage pasienStorage = new PasienStorage();
        DokterStorage dokterStorage = new DokterStorage();

        daftarPasien = pasienStorage.ambilSemua();
        daftarDokter = dokterStorage.ambilSemua();

        // --- Step 1: Pilih Pasien ---
        StringItem step1 = new StringItem(null, "STEP 1 - Pilih Pasien\n");
        step1.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        append(step1);

        cgPasien = new ChoiceGroup(null, ChoiceGroup.EXCLUSIVE);
        for (int i = 0; i < daftarPasien.size(); i++) {
            Pasien p = (Pasien) daftarPasien.elementAt(i);
            cgPasien.append(p.getNama(), null);
        }
        append(cgPasien);

        // Separator
        append(new Spacer(getWidth(), 6));

        // --- Step 2: Pilih Dokter ---
        StringItem step2 = new StringItem(null, "STEP 2 - Pilih Dokter\n");
        step2.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        append(step2);

        cgDokter = new ChoiceGroup(null, ChoiceGroup.EXCLUSIVE);
        for (int i = 0; i < daftarDokter.size(); i++) {
            Dokter d = (Dokter) daftarDokter.elementAt(i);
            cgDokter.append(d.getNama() + " (" + d.getSpesialisasi() + ")", null);
        }
        append(cgDokter);

        // Separator
        append(new Spacer(getWidth(), 6));

        // --- Info ---
        StringItem info = new StringItem(null, "Tekan Simpan untuk mendaftarkan.");
        info.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        append(info);

        // --- Commands ---
        cmdSimpan   = new Command("Simpan", Command.OK, 1);
        cmdKembali  = new Command("Kembali", Command.BACK, 2);
        addCommand(cmdSimpan);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdSimpan) {
            int idxPasien = cgPasien.getSelectedIndex();
            int idxDokter = cgDokter.getSelectedIndex();

            if (idxPasien < 0 || idxDokter < 0) {
                Alert err = new Alert("Peringatan",
                    "Pilih pasien dan dokter terlebih dahulu!",
                    null, AlertType.WARNING);
                err.setTimeout(3000);
                ScreenManager.showAlert(err, this);
                return;
            }

            Pasien pasien = (Pasien) daftarPasien.elementAt(idxPasien);
            Dokter dokter = (Dokter) daftarDokter.elementAt(idxDokter);
            Antrian antrian = antrianService.buatAntrian(pasien, dokter);

            // Konfirmasi sukses
            Alert ok = new Alert("Antrian Terdaftar!");
            ok.setString(
                "No. Antrian: " + antrian.getNoUrut() + "\n\n"
              + "Pasien : " + pasien.getNama() + "\n"
              + "Dokter : " + dokter.getNama() + "\n"
              + "Status : Menunggu\n\n"
              + "Silakan menunggu panggilan.");
            ok.setType(AlertType.CONFIRMATION);
            ok.setTimeout(Alert.FOREVER);
            ScreenManager.showAlert(ok, new AdminDashboardForm());

        } else if (c == cmdKembali) {
            ScreenManager.show(new AdminDashboardForm());
        }
    }
}
