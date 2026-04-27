package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pembayaran;
import service.AntrianService;
import service.PembayaranService;

/**
 * Status Farmasi — matches Stitch design #3.
 * Patient views pharmacy/prescription status with counter number.
 */
public class StatusFarmasiForm extends Form implements CommandListener {

    private Command cmdKembali;

    public StatusFarmasiForm() {
        super("Status Farmasi");

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +=== STATUS FARMASI ===+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // ---- Load patient data ----
        AntrianService antrianSvc = new AntrianService();
        Vector semua = antrianSvc.ambilSemuaAntrian();

        boolean found = false;
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Selesai".equals(a.getStatus())) {
                found = true;
                String nama = a.getPasien() != null && a.getPasien().getNama() != null
                              ? a.getPasien().getNama() : "Pasien";
                String poli = a.getDokter() != null && a.getDokter().getSpesialisasi() != null
                              ? a.getDokter().getSpesialisasi() : "-";
                int loket = (i % 3) + 1; // Simulated counter

                PembayaranService pembSvc = new PembayaranService();
                Pembayaran p = pembSvc.ambilByAntrianId(a.getIdAntrian());
                String bayarStatus = "Belum Bayar";
                if (p != null && p.isStatusLunas()) {
                    bayarStatus = "Lunas";
                }

                StringItem card = new StringItem(null,
                    "  +----------------------+\n"
                  + "  | " + nama + "\n"
                  + "  | Poli: " + poli + "\n"
                  + "  |                      |\n"
                  + "  | Resep: Menunggu       |\n"
                  + "  | Ambil di Loket " + loket + "     |\n"
                  + "  |                      |\n"
                  + "  | Bayar: [" + bayarStatus + "]\n"
                  + "  +----------------------+\n\n");
                card.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                card.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
                append(card);
            }
        }

        if (!found) {
            StringItem empty = new StringItem(null,
                "  Belum ada resep obat\n"
              + "  yang perlu diambil.\n\n"
              + "  Resep akan tersedia\n"
              + "  setelah pemeriksaan\n"
              + "  selesai.\n");
            empty.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_MEDIUM));
            empty.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
            append(empty);
        }

        // ---- Commands ----
        cmdKembali = new Command("Kembali", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdKembali) {
            ScreenManager.show(new PasienMenuForm());
        }
    }
}
