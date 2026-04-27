package ui;

import javax.microedition.lcdui.*;
import model.Pasien;
import model.Dokter;
import model.Antrian;
import service.AntrianService;
import service.PembayaranService;
import storage.DokterStorage;

/**
 * Step 2: Ambil Antrian — matches Stitch design #7.
 * Poli-based selection (Umum, Gigi, Anak, Kandungan).
 * Auto-assigns doctor from selected poli.
 */
public class PasienDaftarStep2 extends Form implements CommandListener {

    private Pasien pasien;
    private Command cmdUmum;
    private Command cmdGigi;
    private Command cmdAnak;
    private Command cmdKandungan;
    private Command cmdKembali;

    public PasienDaftarStep2(Pasien pasien) {
        super("Ambil Antrian");

        this.pasien = pasien;

        setTicker(new Ticker("Hai, " + pasien.getNama() + "! Pilih poliklinik."));

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +---- AMBIL ANTRIAN ----+\n"
          + "  |  Pilih Poliklinik     |\n"
          + "  +-----------------------+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Poli Options ----
        StringItem poli1 = new StringItem(null,
            "  +-----------------------+\n"
          + "  |  1. Poli Umum         |\n"
          + "  +-----------------------+\n\n");
        poli1.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        poli1.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(poli1);

        StringItem poli2 = new StringItem(null,
            "  +-----------------------+\n"
          + "  |  2. Poli Gigi         |\n"
          + "  +-----------------------+\n\n");
        poli2.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        poli2.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(poli2);

        StringItem poli3 = new StringItem(null,
            "  +-----------------------+\n"
          + "  |  3. Poli Anak         |\n"
          + "  +-----------------------+\n\n");
        poli3.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        poli3.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(poli3);

        StringItem poli4 = new StringItem(null,
            "  +-----------------------+\n"
          + "  |  4. Poli Kandungan    |\n"
          + "  +-----------------------+\n\n");
        poli4.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        poli4.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(poli4);

        // ---- Footer hint ----
        StringItem hint = new StringItem(null,
            "  Tekan command sesuai pilihan.\n"
          + "  Dokter akan ditugaskan\n"
          + "  secara otomatis.\n");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // ---- Commands ----
        cmdUmum      = new Command("Umum", Command.SCREEN, 1);
        cmdGigi      = new Command("Gigi", Command.SCREEN, 2);
        cmdAnak      = new Command("Anak", Command.SCREEN, 3);
        cmdKandungan = new Command("Kandungan", Command.SCREEN, 4);
        cmdKembali   = new Command("Kembali", Command.BACK, 5);
        addCommand(cmdUmum);
        addCommand(cmdGigi);
        addCommand(cmdAnak);
        addCommand(cmdKandungan);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdKembali) {
            ScreenManager.show(new PasienDaftarStep1());
            return;
        }

        String poli = null;
        if (c == cmdUmum)      poli = "Umum";
        if (c == cmdGigi)      poli = "Gigi";
        if (c == cmdAnak)      poli = "Anak";
        if (c == cmdKandungan) poli = "Kandungan";

        if (poli != null) {
            daftarAntrian(poli);
        }
    }

    private void daftarAntrian(String poli) {
        DokterStorage dokterStorage = new DokterStorage();
        Dokter dokter = dokterStorage.ambilBySpesialisasi(poli);

        if (dokter == null) {
            Alert alert = new Alert("Tidak Tersedia",
                "Maaf, tidak ada dokter\nyang tersedia untuk\nPoli " + poli + ".",
                null, AlertType.WARNING);
            alert.setTimeout(3000);
            ScreenManager.showAlert(alert, this);
            return;
        }

        AntrianService svc = new AntrianService();
        Antrian antrian = svc.buatAntrian(pasien, dokter);

        // Auto-create payment record
        double biaya = PembayaranService.hitungBiaya(poli);
        PembayaranService pembayaranSvc = new PembayaranService();
        pembayaranSvc.buatPembayaran(antrian, biaya);

        ScreenManager.show(new PasienKonfirmasiForm(antrian, pasien, dokter));
    }
}
