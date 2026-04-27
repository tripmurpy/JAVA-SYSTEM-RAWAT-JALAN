package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Antrian;
import service.AntrianService;

/**
 * Antrean Resep (Pharmacist Queue) — matches Stitch designs #9/#14.
 * Admin/pharmacist view of prescription queue with status management.
 */
public class AntreanResepForm extends Form implements CommandListener {

    private Command cmdKembali;
    private Command cmdRefresh;
    private Vector selesaiList;

    public AntreanResepForm() {
        super("Antrean Resep");

        selesaiList = new Vector();
        loadData();

        // ---- Commands ----
        cmdRefresh = new Command("Refresh", Command.SCREEN, 1);
        cmdKembali = new Command("Kembali", Command.BACK, 2);
        addCommand(cmdRefresh);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    private void loadData() {
        deleteAll();
        selesaiList.removeAllElements();

        AntrianService svc = new AntrianService();
        Vector semua = svc.ambilSemuaAntrian();

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +=== ANTREAN RESEP ===+\n"
          + "  | Farmasi / Apotek    |\n"
          + "  +---------------------+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        // Filter for "Selesai" status (need prescription)
        int count = 0;
        for (int i = 0; i < semua.size(); i++) {
            Antrian a = (Antrian) semua.elementAt(i);
            if ("Selesai".equals(a.getStatus()) || "Diperiksa".equals(a.getStatus())) {
                selesaiList.addElement(a);
                count++;

                String nama = a.getPasien() != null && a.getPasien().getNama() != null
                              ? a.getPasien().getNama() : "Pasien";
                String noUrut = formatNoUrut(a.getNoUrut());
                String poli = a.getDokter() != null && a.getDokter().getSpesialisasi() != null
                              ? a.getDokter().getSpesialisasi() : "-";
                String dokter = a.getDokter() != null && a.getDokter().getNama() != null
                                ? a.getDokter().getNama() : "-";

                String resepStatus = "Selesai".equals(a.getStatus()) ? "Siap" : "Menunggu";

                StringItem card = new StringItem(null,
                    "  +---------------------+\n"
                  + "  | " + nama + "\n"
                  + "  | " + noUrut + " | " + poli + "\n"
                  + "  | Dokter: " + dokter + "\n"
                  + "  |                     |\n"
                  + "  | Resep: [" + resepStatus + "]\n"
                  + "  | Loket: " + ((count % 3) + 1) + "\n"
                  + "  +---------------------+\n\n");
                card.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
                card.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
                append(card);
            }
        }

        if (count == 0) {
            StringItem empty = new StringItem(null,
                "  Belum ada antrean resep.\n"
              + "  Resep muncul setelah\n"
              + "  pasien diperiksa.\n");
            empty.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_MEDIUM));
            empty.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
            append(empty);
        } else {
            StringItem summary = new StringItem(null,
                "  Total: " + count + " resep\n");
            summary.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_SMALL));
            summary.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
            append(summary);
        }
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdRefresh) {
            loadData();
        } else if (c == cmdKembali) {
            ScreenManager.show(new AdminDashboardForm());
        }
    }

    private String formatNoUrut(int no) {
        String num;
        if (no < 10)       num = "00" + no;
        else if (no < 100) num = "0" + no;
        else               num = String.valueOf(no);
        return "#" + num;
    }
}
