package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Antrian;
import service.AntrianService;

/**
 * Monitor Pasien — matches Stitch design #10.
 * Card-style patient items with name, queue number, and status badge.
 */
public class DaftarAntrianForm extends Form implements CommandListener {

    private Command cmdRefresh;
    private Command cmdKembali;
    private Vector daftarAntrian;

    public DaftarAntrianForm() {
        super("Monitor Pasien");

        daftarAntrian = new Vector();
        loadData();

        // ---- Commands ----
        cmdRefresh = new Command("Refresh", Command.SCREEN, 1);
        cmdKembali = new Command("Kembali", Command.BACK, 2);
        addCommand(cmdRefresh);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    private void loadData() {
        // Clear existing items
        deleteAll();

        AntrianService svc = new AntrianService();
        daftarAntrian = svc.ambilSemuaAntrian();

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  +== MONITOR PASIEN ==+\n"
          + "  | " + daftarAntrian.size() + " Pasien Terdaftar    |\n"
          + "  +--------------------+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        if (daftarAntrian.size() == 0) {
            StringItem empty = new StringItem(null,
                "  Belum ada antrian\n"
              + "  hari ini.\n");
            empty.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_MEDIUM));
            empty.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
            append(empty);
            return;
        }

        // ---- Patient Cards ----
        for (int i = 0; i < daftarAntrian.size(); i++) {
            Antrian a = (Antrian) daftarAntrian.elementAt(i);
            String nama = a.getPasien() != null && a.getPasien().getNama() != null
                          ? a.getPasien().getNama() : "Pasien";
            String noUrut = formatNoUrut(a.getNoUrut());
            String status = a.getStatus() != null ? a.getStatus() : "-";
            String poli = a.getDokter() != null && a.getDokter().getSpesialisasi() != null
                          ? a.getDokter().getSpesialisasi() : "-";

            StringItem card = new StringItem(null,
                "  +--------------------+\n"
              + "  | " + nama + "\n"
              + "  | Antrian: " + noUrut + "\n"
              + "  | Poli: " + poli + "\n"
              + "  |    [" + status + "]\n"
              + "  +--------------------+\n\n");
            card.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            card.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
            append(card);
        }

        // ---- Hint ----
        StringItem hint = new StringItem(null,
            "  Gunakan 'Detail' untuk\n"
          + "  melihat/ubah status.\n");
        hint.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_SMALL));
        hint.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(hint);

        // Add Detail command for each patient
        if (daftarAntrian.size() > 0) {
            for (int i = 0; i < daftarAntrian.size(); i++) {
                Antrian a = (Antrian) daftarAntrian.elementAt(i);
                String label = "Detail#" + (i + 1);
                Command cmdDetail = new Command(label, Command.ITEM, i + 10);
                addCommand(cmdDetail);
            }
        }
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdRefresh) {
            loadData();
        } else if (c == cmdKembali) {
            ScreenManager.show(new AdminDashboardForm());
        } else {
            // Handle Detail# commands
            String label = c.getLabel();
            if (label != null && label.startsWith("Detail#")) {
                try {
                    int idx = Integer.parseInt(label.substring(7)) - 1;
                    if (idx >= 0 && idx < daftarAntrian.size()) {
                        Antrian a = (Antrian) daftarAntrian.elementAt(idx);
                        ScreenManager.show(new DetailPasienForm(a));
                    }
                } catch (NumberFormatException e) {
                    // ignore
                }
            }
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
