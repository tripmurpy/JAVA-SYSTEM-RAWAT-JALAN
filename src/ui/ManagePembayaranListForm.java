package ui;

import java.util.Vector;
import javax.microedition.lcdui.*;
import model.Antrian;
import model.Pembayaran;
import service.AntrianService;
import service.PembayaranService;

/**
 * List all payments for admin management.
 * Shows all patients with payment status for navigation to ManagePembayaranForm.
 */
public class ManagePembayaranListForm extends Form implements CommandListener {

    private Command cmdKembali;
    private Vector antrianList;

    public ManagePembayaranListForm() {
        super("Kelola Pembayaran");

        AntrianService antrianSvc = new AntrianService();
        antrianList = antrianSvc.ambilSemuaAntrian();
        PembayaranService pembSvc = new PembayaranService();

        // ---- Header ----
        StringItem header = new StringItem(null,
            "\n"
          + "  += KELOLA PEMBAYARAN =+\n\n");
        header.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
        header.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
        append(header);

        if (antrianList.size() == 0) {
            StringItem empty = new StringItem(null,
                "  Belum ada data antrian.\n");
            empty.setFont(Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_ITALIC, Font.SIZE_MEDIUM));
            empty.setLayout(Item.LAYOUT_CENTER | Item.LAYOUT_NEWLINE_AFTER);
            append(empty);
        }

        for (int i = 0; i < antrianList.size(); i++) {
            Antrian a = (Antrian) antrianList.elementAt(i);
            String nama = a.getPasien() != null && a.getPasien().getNama() != null
                          ? a.getPasien().getNama() : "Pasien";
            String noUrut = formatNoUrut(a.getNoUrut());

            Pembayaran p = pembSvc.ambilByAntrianId(a.getIdAntrian());
            String bayarStatus = "Belum Bayar";
            String biaya = "-";
            if (p != null) {
                bayarStatus = p.isStatusLunas() ? "Lunas" : "Belum Bayar";
                biaya = PembayaranService.formatRupiah(p.getTotalBiaya());
            }

            StringItem card = new StringItem(null,
                "  +--------------------+\n"
              + "  | " + nama + "\n"
              + "  | " + noUrut + " | " + biaya + "\n"
              + "  |    [" + bayarStatus + "]\n"
              + "  +--------------------+\n\n");
            card.setFont(Font.getFont(Font.FACE_MONOSPACE, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            card.setLayout(Item.LAYOUT_LEFT | Item.LAYOUT_NEWLINE_AFTER);
            append(card);

            // Detail command per antrian
            Command cmdDetail = new Command("Kelola#" + (i + 1), Command.ITEM, i + 10);
            addCommand(cmdDetail);
        }

        // ---- Commands ----
        cmdKembali = new Command("Kembali", Command.BACK, 1);
        addCommand(cmdKembali);
        setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdKembali) {
            ScreenManager.show(new AdminDashboardForm());
            return;
        }

        String label = c.getLabel();
        if (label != null && label.startsWith("Kelola#")) {
            try {
                int idx = Integer.parseInt(label.substring(7)) - 1;
                if (idx >= 0 && idx < antrianList.size()) {
                    Antrian a = (Antrian) antrianList.elementAt(idx);
                    PembayaranService pembSvc = new PembayaranService();
                    Pembayaran p = pembSvc.ambilByAntrianId(a.getIdAntrian());
                    if (p != null) {
                        ScreenManager.show(new ManagePembayaranForm(p, a));
                    } else {
                        Alert alert = new Alert("Info",
                            "Belum ada data\npembayaran.", null, AlertType.INFO);
                        alert.setTimeout(2000);
                        ScreenManager.showAlert(alert, this);
                    }
                }
            } catch (NumberFormatException e) {
                // ignore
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
